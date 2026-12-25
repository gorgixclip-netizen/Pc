package com.example.ui.windows

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.WinAccentCyan
import com.example.ui.theme.WinAccentCyanSoft
import com.example.ui.theme.WinSurfaceElevated
import com.example.ui.theme.WinTextMuted
import com.example.ui.theme.WinTextPrimary
import com.example.ui.theme.WinTextSecondary

@Composable
fun NotepadWindow(
    text: String,
    onTextChange: (String) -> Unit,
    onSaveToFile: (String) -> Unit,
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("note_${System.currentTimeMillis() % 1000}.txt") }
    var savedBanner by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(WinSurfaceElevated)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (savedBanner) "Saved to Documents" else "Auto-saved • ${text.length} chars",
                style = MaterialTheme.typography.labelSmall,
                color = if (savedBanner) WinAccentCyan else WinTextSecondary,
            )
            FilledTonalButton(
                onClick = { showSaveDialog = true },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = WinAccentCyanSoft,
                    contentColor = WinAccentCyan,
                ),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save .txt", style = MaterialTheme.typography.labelSmall)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(10.dp),
        ) {
            if (text.isEmpty()) {
                Text(
                    text = "Write notes here… Saved automatically across restarts.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                    color = WinTextMuted,
                )
            }
            BasicTextField(
                value = text,
                onValueChange = {
                    savedBanner = false
                    onTextChange(it)
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = WinTextPrimary,
                    fontFamily = MonoFontFamily,
                ),
                cursorBrush = SolidColor(WinAccentCyan),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = WinSurfaceElevated,
            title = { Text("Save to Documents", color = WinTextPrimary) },
            text = {
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { fileName = it },
                    label = { Text("File name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveToFile(fileName)
                        savedBanner = true
                        showSaveDialog = false
                    },
                ) { Text("Save", color = WinAccentCyan) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
            },
        )
    }
}
