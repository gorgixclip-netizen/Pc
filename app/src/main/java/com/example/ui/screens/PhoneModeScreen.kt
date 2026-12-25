package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.InstalledAppInfo
import com.example.model.MainUiState
import com.example.model.PermissionId
import com.example.ui.components.Win11LogoMark
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentBlue
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderActive
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinCanvasDeep
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import com.example.ui.theme.WinWarning
import com.example.ui.windows.PermissionsWindow

@Composable
fun PhoneModeScreen(
    state: MainUiState,
    onTogglePcMode: (Boolean) -> Unit,
    onOpenPermissionSettings: (PermissionId) -> Unit,
    onRefreshPermissions: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
) {
    var showPermissionsSheet by remember { mutableStateOf(false) }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_wallpaper_phone_dark)
    } else null

    val grantedCount = state.permissions.count { it.isGranted }
    val totalPerms = state.permissions.size.coerceAtLeast(1)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WinCanvasDeep),
    ) {
        AsyncImage(
            model = R.drawable.img_wallpaper_phone_dark,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x55070B14),
                            Color(0x99070B14),
                            Color(0xEA070B14),
                        )
                    )
                ),
        )

        if (showPermissionsSheet) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Permission Manager",
                        style = MaterialTheme.typography.headlineSmall,
                        color = WinTextPrimary,
                    )
                    Surface(
                        onClick = { showPermissionsSheet = false },
                        color = WinSurfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(0.7.dp, WinBorderSubtle, RoundedCornerShape(10.dp)),
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.labelLarge,
                            color = WinAccentCyan,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xE6131A27))
                        .border(0.8.dp, WinBorderSubtle, RoundedCornerShape(14.dp)),
                ) {
                    PermissionsWindow(
                        permissions = state.permissions,
                        onRefresh = onRefreshPermissions,
                        onOpenPermissionSettings = onOpenPermissionSettings,
                        onOpenDeveloperOptions = onOpenDeveloperOptions,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .widthIn(max = 560.dp)
                    .align(Alignment.TopCenter),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Brand Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Win11LogoMark(size = 24.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Windows 11 Phone Desktop",
                            style = MaterialTheme.typography.titleMedium,
                            color = WinTextPrimary,
                        )
                        Text(
                            text = "Latest Edition • Compact Workspace",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextSecondary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(WinSurfaceCard)
                            .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(99.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = state.telemetry.clockTime.ifEmpty { "Live" },
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = WinAccentCyan,
                        )
                    }
                }

                // Hero PC Mode ON/OFF Switch Card
                val heroBorder by animateColorAsState(
                    if (state.isPcMode) WinBorderActive else WinBorderSubtle,
                    label = "hero_border",
                )
                val heroShape = RoundedCornerShape(18.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(heroShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xD8152136), Color(0xD80E1626)),
                            )
                        )
                        .border(1.dp, heroBorder, heroShape)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(WinAccentCyanSoft)
                                .border(0.8.dp, WinAccentCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (state.isPcMode) Icons.Rounded.DesktopWindows else Icons.Rounded.Smartphone,
                                contentDescription = null,
                                tint = WinAccentCyan,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PC MODE",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = WinTextPrimary,
                            )
                            Text(
                                text = "ফোনকে Landscape Windows 11 Desktop-এ রূপান্তর করুন",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = BengaliFontFamily),
                                color = WinTextSecondary,
                            )
                        }
                        Switch(
                            checked = state.isPcMode,
                            onCheckedChange = onTogglePcMode,
                            modifier = Modifier.testTag("pc_mode_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WinAccentBlue,
                                uncheckedThumbColor = WinTextSecondary,
                                uncheckedTrackColor = Color(0x33FFFFFF),
                            ),
                        )
                    }

                    Button(
                        onClick = { onTogglePcMode(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("enter_pc_mode_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WinAccentBlue,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(Icons.Rounded.DesktopWindows, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Launch Windows 11 Desktop (Landscape)",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(WinSuccess),
                        )
                        Text(
                            text = "Phone Mode Active • Saved preference persists across restarts",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextSecondary,
                        )
                    }
                }

                // Live System Status Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CompactStatusChip(
                        modifier = Modifier.weight(1f),
                        icon = if (state.telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        label = "Network",
                        value = if (state.telemetry.isWifiConnected) "Online" else "Offline",
                        tint = if (state.telemetry.isWifiConnected) WinAccentCyan else WinTextSecondary,
                    )
                    CompactStatusChip(
                        modifier = Modifier.weight(1f),
                        icon = if (state.telemetry.isBluetoothEnabled) Icons.Rounded.Bluetooth else Icons.Rounded.BluetoothDisabled,
                        label = "Bluetooth",
                        value = if (state.telemetry.isBluetoothEnabled) "ON" else "OFF",
                        tint = if (state.telemetry.isBluetoothEnabled) WinAccentCyan else WinTextSecondary,
                    )
                    CompactStatusChip(
                        modifier = Modifier.weight(1f),
                        icon = if (state.telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        label = "Battery",
                        value = "${state.telemetry.batteryPercent}%",
                        tint = if (state.telemetry.batteryPercent <= 20) WinWarning else WinSuccess,
                    )
                }

                // Permissions Manager Card
                val cardShape = RoundedCornerShape(14.dp)
                Surface(
                    onClick = { showPermissionsSheet = true },
                    color = WinSurfaceCard,
                    shape = cardShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, WinBorderSubtle, cardShape)
                        .testTag("open_permissions_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(WinSuccess.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = WinSuccess, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Permission Manager",
                                style = MaterialTheme.typography.titleSmall,
                                color = WinTextPrimary,
                            )
                            Text(
                                text = "$grantedCount / $totalPerms টি Permission চালু আছে • সেটিংস খুলুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                                color = WinTextSecondary,
                            )
                        }
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(16.dp))
                    }
                }

                // Installed Apps Preview Row
                if (state.installedApps.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Detected Apps (${state.installedApps.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = WinTextPrimary,
                        )
                        Text(
                            text = "Tap to open",
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextSecondary,
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(state.installedApps.take(12), key = { "${it.packageName}/${it.activityName}" }) { app ->
                            Column(
                                modifier = Modifier
                                    .width(66.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WinSurfaceCard)
                                    .border(0.6.dp, WinBorderSubtle, RoundedCornerShape(12.dp))
                                    .clickable { onLaunchApp(app) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (app.iconBitmap != null) {
                                    Image(
                                        bitmap = app.iconBitmap.asImageBitmap(),
                                        contentDescription = app.label,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp)),
                                    )
                                } else {
                                    Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = WinAccentCyan, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WinTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                // Honest Multi-Window Notice
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x88151E2E))
                        .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = WinAccentCyan,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Android-এর নিরাপত্তা নীতি অনুযায়ী বাইরের অ্যাপগুলো সরাসরি এই অ্যাপের ভেতরে আঁকা যায় না। তাই PC Mode-এ built-in টুলগুলো (This PC, File Explorer, Recycle Bin, Browser, Notepad, Settings, Permissions) draggable উইন্ডোতে চলে এবং ফোনের অন্যান্য অ্যাপ Android Freeform / Split-Screen মোডে খোলার চেষ্টা করা হয়।",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                        color = WinTextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactStatusChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = WinTextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary, maxLines = 1)
    }
}
