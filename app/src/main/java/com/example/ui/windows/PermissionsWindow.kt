package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PermissionId
import com.example.model.PermissionItem
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinSuccess
import com.example.ui.theme.WinSuccessSoft
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import com.example.ui.theme.WinWarning
import com.example.ui.theme.WinWarningSoft

@Composable
fun PermissionsWindow(
    permissions: List<PermissionItem>,
    onRefresh: () -> Unit,
    onOpenPermissionSettings: (PermissionId) -> Unit,
    onOpenDeveloperOptions: () -> Unit,
) {
    val grantedCount = permissions.count { it.isGranted }

    Column(modifier = Modifier.fillMaxSize()) {
        // Summary strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Permission Manager ($grantedCount/${permissions.size} Active)",
                    style = MaterialTheme.typography.titleSmall,
                    color = WinTextPrimary,
                )
                Text(
                    text = "কোনো Permission জোর করে চালু করা হয় না; প্রতিটি Settings থেকে নিজে চালু করুন।",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                    color = WinTextSecondary,
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = "Refresh permission status",
                    tint = WinAccentCyan,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(permissions, key = { it.id.name }) { item ->
                PermissionRowCard(
                    item = item,
                    onOpenSettings = { onOpenPermissionSettings(item.id) },
                )
            }

            item {
                val shape = RoundedCornerShape(10.dp)
                Surface(
                    color = WinAccentCyanSoft,
                    shape = shape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.7.dp, WinAccentCyan.copy(alpha = 0.35f), shape),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Freeform Windows Tip",
                                style = MaterialTheme.typography.labelLarge,
                                color = WinAccentCyan,
                            )
                            Text(
                                text = "অন্য অ্যাপকে ছোট ভাসমান উইন্ডোতে খুলতে Android Developer Options → 'Enable freeform windows' ও 'Force activities to be resizeable' চালু করতে পারেন।",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                                color = WinTextPrimary,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = onOpenDeveloperOptions,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = WinAccentCyan.copy(alpha = 0.2f),
                                contentColor = WinAccentCyan,
                            ),
                        ) {
                            Text("Dev Opts", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRowCard(
    item: PermissionItem,
    onOpenSettings: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        color = WinSurfaceCard,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.7.dp, WinBorderSubtle, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (item.isGranted) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = if (item.isGranted) WinSuccess else WinWarning,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = WinTextPrimary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (item.isGranted) WinSuccessSoft else WinWarningSoft)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    ) {
                        Text(
                            text = if (item.isGranted) "ON" else "OFF",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.isGranted) WinSuccess else WinWarning,
                        )
                    }
                }
                Text(
                    text = item.subtitleBn,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                    color = WinTextSecondary,
                )
            }
            Spacer(Modifier.width(6.dp))
            FilledTonalButton(
                onClick = onOpenSettings,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WinAccentCyanSoft,
                    contentColor = WinAccentCyan,
                ),
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(item.actionLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
