package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DesktopAppType
import com.example.model.InstalledAppInfo
import com.example.model.SystemTelemetry
import com.example.model.WindowState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinTaskbarSurface
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

private val PinnedTaskbarApps = listOf(
    DesktopAppType.FILE_EXPLORER,
    DesktopAppType.BROWSER,
    DesktopAppType.GAMES_HUB,
    DesktopAppType.INSTALLED_APPS,
    DesktopAppType.THIS_PC,
    DesktopAppType.PERMISSIONS,
)

@Composable
fun DesktopTaskbar(
    compact: Boolean,
    windows: List<WindowState>,
    recentExternalApps: List<InstalledAppInfo>,
    activeWindowId: String?,
    isStartOpen: Boolean,
    isSearchOpen: Boolean,
    isControlPanelOpen: Boolean,
    telemetry: SystemTelemetry,
    onToggleStart: () -> Unit,
    onToggleSearch: () -> Unit,
    onTaskbarAppClick: (DesktopAppType) -> Unit,
    onLaunchExternalApp: (InstalledAppInfo) -> Unit,
    onToggleControlPanel: () -> Unit,
    onShowDesktop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val barHeight = if (compact) 40.dp else 46.dp
    val openTypes = windows.map { it.type }.distinct()
    val taskbarTypes = (PinnedTaskbarApps + openTypes).distinct()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(barHeight)
            .background(WinTaskbarSurface)
            .border(width = 0.6.dp, color = WinBorderSubtle),
    ) {
        // Centered Start + Search + Running Desktop Apps + Recent External Apps/Games
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 4.dp, end = 128.dp)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            // Start Button
            val startCd = stringResource(R.string.start_button_desc)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isStartOpen) WinAccentCyanSoft else Color.Transparent)
                    .clickable(onClick = onToggleStart)
                    .semantics { contentDescription = startCd }
                    .testTag("taskbar_start_button"),
                contentAlignment = Alignment.Center,
            ) {
                Win11LogoMark(size = 18.dp)
            }

            // Search Pill
            val searchCd = stringResource(R.string.search_hint)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(34.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isSearchOpen) WinAccentCyanSoft else Color(0x18FFFFFF))
                    .border(0.6.dp, WinBorderSubtle, RoundedCornerShape(7.dp))
                    .clickable(onClick = onToggleSearch)
                    .semantics { contentDescription = searchCd }
                    .testTag("taskbar_search_button"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = if (isSearchOpen) WinAccentCyan else WinTextPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }

            Spacer(Modifier.width(2.dp))

            // Pinned & Running Desktop Apps
            taskbarTypes.forEach { type ->
                val count = windows.count { it.type == type }
                val activeWin = windows.firstOrNull { it.type == type && it.id == activeWindowId && !it.isMinimized }
                val isOpen = count > 0
                val isFocused = activeWin != null
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(width = 34.dp, height = 34.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            when {
                                isFocused -> WinAccentCyanSoft
                                isOpen -> Color(0x14FFFFFF)
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onTaskbarAppClick(type) }
                        .testTag("taskbar_app_${type.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    DesktopAppBadge(type = type, size = 20.dp)
                    if (isOpen) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 2.dp)
                                .width(if (isFocused) 14.dp else 6.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (isFocused) WinAccentCyan else WinTextSecondary),
                        )
                    }
                    if (count > 1) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 2.dp, end = 2.dp)
                                .size(12.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(WinAccentCyan),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF070B14),
                            )
                        }
                    }
                }
            }

            if (recentExternalApps.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .width(1.dp)
                        .height(18.dp)
                        .background(WinBorderSubtle)
                )
                recentExternalApps.take(3).forEach { extApp ->
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Color(0x14FFFFFF))
                            .clickable { onLaunchExternalApp(extApp) },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (extApp.iconBitmap != null) {
                            Image(
                                bitmap = extApp.iconBitmap.asImageBitmap(),
                                contentDescription = extApp.label,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                            )
                        } else {
                            Icon(Icons.Rounded.Apps, contentDescription = extApp.label, tint = WinAccentCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Right System Tray
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val trayCd = stringResource(R.string.control_panel_desc)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (isControlPanelOpen) WinAccentCyanSoft else Color.Transparent)
                    .clickable(onClick = onToggleControlPanel)
                    .semantics { contentDescription = trayCd }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("taskbar_control_panel_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = if (telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                    contentDescription = stringResource(R.string.wifi_status),
                    tint = if (telemetry.isWifiConnected) WinTextPrimary else WinTextSecondary,
                    modifier = Modifier.size(13.dp),
                )
                Icon(
                    imageVector = if (telemetry.isBluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                    contentDescription = stringResource(R.string.bluetooth_status),
                    tint = if (telemetry.isBluetoothEnabled) WinAccentCyan else WinTextSecondary,
                    modifier = Modifier.size(13.dp),
                )
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.volume_status),
                    tint = WinTextPrimary,
                    modifier = Modifier.size(13.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = stringResource(R.string.battery_status),
                        tint = if (telemetry.isCharging) WinSuccess else WinTextPrimary,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "${telemetry.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = WinTextPrimary,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = telemetry.clockTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = WinTextPrimary,
                    )
                    if (!compact) {
                        Text(
                            text = telemetry.clockDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextSecondary,
                        )
                    }
                }
            }

            val showDesktopCd = stringResource(R.string.show_desktop)
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .height(barHeight)
                    .clickable(onClick = onShowDesktop)
                    .semantics { contentDescription = showDesktopCd }
                    .padding(start = 3.dp, top = 8.dp, bottom = 8.dp)
                    .background(WinBorderSubtle),
            )
        }
    }
}
