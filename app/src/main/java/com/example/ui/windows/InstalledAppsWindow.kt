package com.example.ui.windows

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AppLaunchMode
import com.example.model.InstalledAppInfo
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextMuted
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

@Composable
fun InstalledAppsWindow(
    apps: List<InstalledAppInfo>,
    isLoading: Boolean,
    launchMode: AppLaunchMode,
    pinnedPackages: Set<String>,
    onSelectLaunchMode: (AppLaunchMode) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var onlyMultiWindowReady by remember { mutableStateOf(false) }

    val filtered = remember(apps, query, onlyMultiWindowReady) {
        apps.filter { app ->
            val matchesQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            val matchesMulti = !onlyMultiWindowReady || app.supportsResizeable
            matchesQuery && matchesMulti
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search + launch mode bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x44000000))
                    .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = WinTextMuted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search ${apps.size} installed apps…",
                            style = MaterialTheme.typography.labelMedium,
                            color = WinTextMuted,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = WinTextPrimary),
                        cursorBrush = SolidColor(WinAccentCyan),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            IconButton(onClick = onRefresh) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = "Refresh installed apps",
                    tint = WinAccentCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Launch Mode selector chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppLaunchMode.entries.forEach { mode ->
                FilterChip(
                    selected = launchMode == mode,
                    onClick = { onSelectLaunchMode(mode) },
                    label = {
                        Text(
                            text = when (mode) {
                                AppLaunchMode.FREEFORM_WINDOW -> "Freeform"
                                AppLaunchMode.SPLIT_ADJACENT -> "Split"
                                AppLaunchMode.STANDARD_TASK -> "Full"
                            },
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = WinAccentCyanSoft,
                        selectedLabelColor = WinAccentCyan,
                    ),
                )
            }
            Spacer(Modifier.weight(1f))
            FilterChip(
                selected = onlyMultiWindowReady,
                onClick = { onlyMultiWindowReady = !onlyMultiWindowReady },
                label = {
                    Text("Resizeable", style = MaterialTheme.typography.labelSmall)
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = WinSuccess.copy(alpha = 0.2f),
                    selectedLabelColor = WinSuccess,
                ),
            )
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(26.dp), color = WinAccentCyan, strokeWidth = 2.dp)
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No matching apps found", style = MaterialTheme.typography.bodyMedium, color = WinTextSecondary)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(filtered, key = { "${it.packageName}/${it.activityName}" }) { app ->
                    val isPinned = app.packageName in pinnedPackages
                    val shape = RoundedCornerShape(10.dp)
                    Column(
                        modifier = Modifier
                            .clip(shape)
                            .background(WinSurfaceCard)
                            .border(
                                0.7.dp,
                                if (isPinned) WinAccentCyan.copy(alpha = 0.45f) else WinBorderSubtle,
                                shape,
                            )
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Tiny badge indicating multi-window resizeability
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (app.supportsResizeable) WinSuccess.copy(alpha = 0.16f)
                                        else Color(0x22F5B942)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = if (app.supportsResizeable) "MW" else "STD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (app.supportsResizeable) WinSuccess else Color(0xFFF5B942),
                                )
                            }
                            Row {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = if (isPinned) "Unpin from desktop" else "Pin to desktop",
                                    tint = if (isPinned) WinAccentCyan else WinTextMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onTogglePin(app.packageName) },
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = "App info",
                                    tint = WinTextMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onOpenAppInfo(app.packageName) },
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        if (app.iconBitmap != null) {
                            Image(
                                bitmap = app.iconBitmap.asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = app.label,
                                tint = WinAccentCyan,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = WinTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
