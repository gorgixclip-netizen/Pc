package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SdStorage
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DesktopAppType
import com.example.model.SystemTelemetry
import com.example.system.formatBytes
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentBlue
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

@Composable
fun ThisPcWindow(
    telemetry: SystemTelemetry,
    detectedAppsCount: Int,
    grantedPermissionsCount: Int,
    totalPermissionsCount: Int,
    onRefresh: () -> Unit,
    onOpenApp: (DesktopAppType) -> Unit,
) {
    val usedStorage = (telemetry.totalStorageBytes - telemetry.availableStorageBytes).coerceAtLeast(0L)
    val storageProgress = if (telemetry.totalStorageBytes > 0L) {
        (usedStorage.toFloat() / telemetry.totalStorageBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val usedRam = (telemetry.totalRamBytes - telemetry.availableRamBytes).coerceAtLeast(0L)
    val ramProgress = if (telemetry.totalRamBytes > 0L) {
        (usedRam.toFloat() / telemetry.totalRamBytes.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${telemetry.manufacturer} ${telemetry.deviceModel}",
                    style = MaterialTheme.typography.titleMedium,
                    color = WinTextPrimary,
                )
                Text(
                    text = "Android ${telemetry.androidVersion} (API ${telemetry.sdkInt}) • ${telemetry.screenResolution} @ ${telemetry.refreshRateHz}Hz",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = WinTextSecondary,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh system telemetry",
                    tint = WinAccentCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        // Storage & RAM drives row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DriveMeterCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.SdStorage,
                title = "Internal Disk (C:)",
                detail = "${formatBytes(usedStorage)} / ${formatBytes(telemetry.totalStorageBytes)}",
                subDetail = "${formatBytes(telemetry.availableStorageBytes)} free",
                progress = storageProgress,
                accent = WinAccentCyan,
                onClick = { onOpenApp(DesktopAppType.FILE_EXPLORER) },
            )
            DriveMeterCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Memory,
                title = "Memory (RAM)",
                detail = "${formatBytes(usedRam)} / ${formatBytes(telemetry.totalRamBytes)}",
                subDetail = "${formatBytes(telemetry.availableRamBytes)} free",
                progress = ramProgress,
                accent = WinAccentBlue,
                onClick = null,
            )
        }

        // Hardware spec compact grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MiniSpecCard(
                modifier = Modifier.weight(1f),
                icon = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                label = "Battery",
                value = "${telemetry.batteryPercent}%" + if (telemetry.isCharging) " ⚡" else "",
                tint = WinSuccess,
            )
            MiniSpecCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.DeveloperBoard,
                label = "CPU",
                value = "${telemetry.cpuCores} Cores",
                tint = WinAccentCyan,
            )
            MiniSpecCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.PhoneAndroid,
                label = "Apps",
                value = "$detectedAppsCount",
                tint = Color(0xFFA78BFA),
            )
        }

        // Quick shortcuts
        Text(
            text = "Quick Access",
            style = MaterialTheme.typography.labelMedium,
            color = WinTextSecondary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickLinkTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Folder,
                title = "File Explorer",
                subtitle = "Local & Phone SAF",
                onClick = { onOpenApp(DesktopAppType.FILE_EXPLORER) },
            )
            QuickLinkTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Shield,
                title = "Permissions",
                subtitle = "$grantedPermissionsCount/$totalPermissionsCount Active",
                onClick = { onOpenApp(DesktopAppType.PERMISSIONS) },
            )
        }
    }
}

@Composable
private fun DriveMeterCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    detail: String,
    subDetail: String,
    progress: Float,
    accent: Color,
    onClick: (() -> Unit)?,
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = WinTextPrimary,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = accent,
            trackColor = Color(0x28FFFFFF),
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
            color = WinTextPrimary,
        )
        Text(
            text = subDetail,
            style = MaterialTheme.typography.labelSmall,
            color = WinTextSecondary,
        )
    }
}

@Composable
private fun MiniSpecCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = WinTextSecondary)
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = WinTextPrimary,
            )
        }
    }
}

@Composable
private fun QuickLinkTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(WinAccentCyan.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = WinTextSecondary)
        }
    }
}
