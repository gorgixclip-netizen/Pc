package com.example.ui.windows

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ExplorerEntry
import com.example.system.formatBytes
import com.example.ui.FileExplorerState
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinBorderSubtle
import com.example.ui.theme.WinDanger
import com.example.ui.theme.WinSurfaceCard
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextMuted
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary
import java.io.File

@Composable
fun FileExplorerWindow(
    state: FileExplorerState,
    onNavigateUp: () -> Unit,
    onRefresh: () -> Unit,
    onOpenLocalFolder: (File) -> Unit,
    onOpenSafTree: (Uri, String?) -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateNoteFile: (String, String) -> Unit,
    onPreviewLocalFile: (ExplorerEntry) -> Unit,
    onClosePreview: () -> Unit,
    onMoveToTrash: (ExplorerEntry) -> Unit,
) {
    val context = LocalContext.current
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewNoteDialog by remember { mutableStateOf(false) }
    var folderNameInput by remember { mutableStateOf("") }
    var noteNameInput by remember { mutableStateOf("") }
    var noteContentInput by remember { mutableStateOf("") }

    val safLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri ->
        if (uri != null) {
            onOpenSafTree(uri, uri.lastPathSegment?.substringAfterLast(':') ?: "Phone Storage")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Compact Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Go up",
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
            // Path bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x33000000))
                    .border(0.6.dp, WinBorderSubtle, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            ) {
                val pathLabel = if (state.activeSafUri != null) {
                    "Phone / ${state.safFolderLabel ?: "Folder"}"
                } else {
                    "Workspace / ${state.currentLocalDir.name}"
                }
                Text(
                    text = pathLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                    color = WinTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { safLauncher.launch(null) }) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = "Browse phone folder via Storage Access Framework",
                    tint = WinAccentCyan,
                    modifier = Modifier.size(16.dp),
                )
            }
            if (state.activeSafUri == null) {
                IconButton(onClick = { showNewFolderDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.CreateNewFolder,
                        contentDescription = "New folder",
                        tint = WinTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                IconButton(onClick = { showNewNoteDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.NoteAdd,
                        contentDescription = "New text file",
                        tint = WinTextSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            IconButton(onClick = onRefresh) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh folder",
                    tint = WinTextSecondary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        // Info note
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinAccentCyan.copy(alpha = 0.08f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (state.activeSafUri != null) {
                    "Phone folder (SAF) • Read-only preview"
                } else {
                    "App Workspace • Tap folder icon above to browse Phone Storage via Android SAF"
                },
                style = MaterialTheme.typography.labelSmall,
                color = WinTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (state.previewFileName != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = state.previewFileName,
                        style = MaterialTheme.typography.titleSmall,
                        color = WinTextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onClosePreview) {
                        Text("Close", style = MaterialTheme.typography.labelLarge, color = WinAccentCyan)
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x33000000))
                        .border(0.7.dp, WinBorderSubtle, RoundedCornerShape(8.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp),
                ) {
                    Text(
                        text = state.previewFileContent.orEmpty(),
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        color = WinTextPrimary,
                    )
                }
            }
        } else if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = WinAccentCyan, strokeWidth = 2.dp)
            }
        } else if (state.entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = WinTextMuted,
                        modifier = Modifier.size(28.dp),
                    )
                    Text("This folder is empty", style = MaterialTheme.typography.bodyMedium, color = WinTextSecondary)
                    Text(
                        "Create a folder/note or open a phone folder with SAF",
                        style = MaterialTheme.typography.labelSmall,
                        color = WinTextMuted,
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(state.entries, key = { it.path }) { entry ->
                    ExplorerRow(
                        entry = entry,
                        canDelete = entry.contentUriString == null,
                        onOpen = {
                            if (entry.contentUriString != null) {
                                runCatching {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse(entry.contentUriString)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(viewIntent)
                                }
                            } else if (entry.isDirectory) {
                                onOpenLocalFolder(File(entry.path))
                            } else {
                                onPreviewLocalFile(entry)
                            }
                        },
                        onDelete = { onMoveToTrash(entry) },
                    )
                }
            }
        }
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            containerColor = WinSurfaceElevated,
            title = { Text("New Folder", color = WinTextPrimary) },
            text = {
                OutlinedTextField(
                    value = folderNameInput,
                    onValueChange = { folderNameInput = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateFolder(folderNameInput)
                        folderNameInput = ""
                        showNewFolderDialog = false
                    },
                ) { Text("Create", color = WinAccentCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showNewNoteDialog) {
        AlertDialog(
            onDismissRequest = { showNewNoteDialog = false },
            containerColor = WinSurfaceElevated,
            title = { Text("New Text File", color = WinTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = noteNameInput,
                        onValueChange = { noteNameInput = it },
                        label = { Text("File name (e.g. notes.txt)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = noteContentInput,
                        onValueChange = { noteContentInput = it },
                        label = { Text("Content") },
                        maxLines = 4,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreateNoteFile(noteNameInput, noteContentInput)
                        noteNameInput = ""
                        noteContentInput = ""
                        showNewNoteDialog = false
                    },
                ) { Text("Save", color = WinAccentCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showNewNoteDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun ExplorerRow(
    entry: ExplorerEntry,
    canDelete: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        onClick = onOpen,
        color = WinSurfaceCard,
        shape = shape,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.6.dp, WinBorderSubtle, shape),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (entry.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                contentDescription = null,
                tint = if (entry.isDirectory) Color(0xFFFBBF24) else WinAccentCyan,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WinTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (entry.isDirectory) "Folder" else formatBytes(entry.sizeBytes),
                    style = MaterialTheme.typography.labelSmall,
                    color = WinTextSecondary,
                )
            }
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Move to Recycle Bin",
                        tint = WinDanger.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
