package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.AppLaunchMode
import com.example.model.WallpaperOption
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderActive
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

@Composable
fun SettingsWindow(
    wallpaper: WallpaperOption,
    launchMode: AppLaunchMode,
    compactTaskbar: Boolean,
    snapEnabled: Boolean,
    rotationLocked: Boolean,
    forceSystemLandscape: Boolean,
    showFloatingOverlayBar: Boolean,
    canDrawOverlays: Boolean,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onSelectLaunchMode: (AppLaunchMode) -> Unit,
    onToggleCompactTaskbar: (Boolean) -> Unit,
    onToggleSnapEnabled: (Boolean) -> Unit,
    onToggleRotationLock: () -> Unit,
    onToggleForceSystemLandscape: () -> Unit,
    onToggleShowFloatingOverlayBar: () -> Unit,
    onOpenOverlayPermission: () -> Unit,
    onOpenDeveloperOptions: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Wallpaper picker
        Text("Wallpaper", style = MaterialTheme.typography.titleSmall, color = WinTextPrimary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            WallpaperOption.entries.forEach { option ->
                val isSelected = wallpaper == option
                val shape = RoundedCornerShape(10.dp)
                val previewPainter = if (LocalInspectionMode.current) painterResource(option.resId) else null
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(shape)
                        .border(if (isSelected) 1.5.dp else 0.7.dp, if (isSelected) WinBorderActive else WinBorderSubtle, shape)
                        .clickable { onSelectWallpaper(option) },
                ) {
                    AsyncImage(
                        model = option.resId,
                        contentDescription = option.label,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(androidx.compose.ui.graphics.Color(0x99070B14))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(option.label, style = MaterialTheme.typography.labelSmall, color = WinTextPrimary, modifier = Modifier.weight(1f))
                        if (isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = WinAccentCyan, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Launch mode settings
        Text("External App Window Mode", style = MaterialTheme.typography.titleSmall, color = WinTextPrimary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AppLaunchMode.entries.forEach { mode ->
                val shape = RoundedCornerShape(10.dp)
                Surface(
                    onClick = { onSelectLaunchMode(mode) },
                    color = WinSurfaceCard,
                    shape = shape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            0.7.dp,
                            if (launchMode == mode) WinBorderActive else WinBorderSubtle,
                            shape,
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = launchMode == mode,
                            onClick = { onSelectLaunchMode(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = WinAccentCyan),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mode.label, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary)
                            Text(
                                mode.descBn,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                                color = WinTextSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Persistent PC Mode Overlay & Rotation
        Text("Persistent PC Mode & Rotation", style = MaterialTheme.typography.titleSmall, color = WinTextPrimary)
        SettingToggleRow(
            title = "Force Landscape Over Apps & Games",
            subtitle = "Keep phone rotated in Landscape across other apps (needs Overlay permission)",
            checked = forceSystemLandscape,
            onCheckedChange = { onToggleForceSystemLandscape() },
        )
        SettingToggleRow(
            title = "Floating Win11 Control Bar",
            subtitle = "Stay visible on top of games/apps so PC Mode stays ON",
            checked = showFloatingOverlayBar,
            onCheckedChange = { onToggleShowFloatingOverlayBar() },
        )
        if (!canDrawOverlays) {
            FilledTonalButton(
                onClick = onOpenOverlayPermission,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WinAccentCyanSoft,
                    contentColor = WinAccentCyan,
                ),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Grant Display Over Other Apps Permission", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Compact Toggle Settings
        Text("Desktop & Taskbar", style = MaterialTheme.typography.titleSmall, color = WinTextPrimary)
        SettingToggleRow(
            title = "Compact Taskbar",
            subtitle = "Keep bottom Windows 11 taskbar slim & centered",
            checked = compactTaskbar,
            onCheckedChange = onToggleCompactTaskbar,
        )
        SettingToggleRow(
            title = "Window Snap Layouts",
            subtitle = "Enable Snap picker inside window title bars",
            checked = snapEnabled,
            onCheckedChange = onToggleSnapEnabled,
        )
        SettingToggleRow(
            title = "Lock Single Landscape Side",
            subtitle = "Prevent sensor flips while in PC Mode",
            checked = rotationLocked,
            onCheckedChange = { onToggleRotationLock() },
        )

        Spacer(Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = onOpenDisplaySettings,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WinAccentCyanSoft,
                    contentColor = WinAccentCyan,
                ),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Display Settings", style = MaterialTheme.typography.labelSmall)
            }
            FilledTonalButton(
                onClick = onOpenDeveloperOptions,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WinAccentCyanSoft,
                    contentColor = WinAccentCyan,
                ),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Developer Options", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WinSurfaceCard)
            .border(0.7.dp, WinBorderSubtle, shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = WinTextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = WinTextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = WinAccentCyan,
                checkedTrackColor = WinAccentCyanSoft,
            ),
        )
    }
}
