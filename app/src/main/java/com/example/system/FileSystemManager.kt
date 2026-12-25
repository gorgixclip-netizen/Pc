package com.example.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import com.example.model.ExplorerEntry
import com.example.model.RecycleBinEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class FileSystemManager(private val context: Context) {

    val workspaceRoot: File
        get() = File(context.getExternalFilesDir(null) ?: context.filesDir, "DesktopWorkspace").apply {
            if (!exists()) mkdirs()
            listOf("Documents", "Downloads", "Pictures").forEach { sub ->
                File(this, sub).apply { if (!exists()) mkdirs() }
            }
        }

    private val recycleDir: File
        get() = File(context.filesDir, "recycle_bin").apply {
            if (!exists()) mkdirs()
        }

    private val recycleIndexFile: File
        get() = File(recycleDir, "index.json")

    suspend fun listLocalDirectory(dir: File): List<ExplorerEntry> = withContext(Dispatchers.IO) {
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()
        val children = dir.listFiles() ?: return@withContext emptyList()
        children
            .map { f ->
                ExplorerEntry(
                    name = f.name,
                    path = f.absolutePath,
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                    lastModified = f.lastModified(),
                )
            }
            .sortedWith(compareByDescending<ExplorerEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    suspend fun listSafTree(treeUri: Uri): List<ExplorerEntry> = withContext(Dispatchers.IO) {
        val result = mutableListOf<ExplorerEntry>()
        try {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            )
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                while (cursor.moveToNext()) {
                    val childDocId = if (idCol >= 0) cursor.getString(idCol) else continue
                    val name = if (nameCol >= 0) cursor.getString(nameCol) ?: "Item" else "Item"
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol) ?: "" else ""
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                    val modified = if (modCol >= 0) cursor.getLong(modCol) else 0L
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childDocId)
                    result.add(
                        ExplorerEntry(
                            name = name,
                            path = docUri.toString(),
                            isDirectory = mime == DocumentsContract.Document.MIME_TYPE_DIR,
                            sizeBytes = size,
                            lastModified = modified,
                            contentUriString = docUri.toString(),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            return@withContext emptyList()
        }
        result.sortedWith(compareByDescending<ExplorerEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    suspend fun createFolder(parent: File, folderName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = folderName.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_")
        if (clean.isEmpty()) return@withContext false
        val target = File(parent, clean)
        target.mkdirs()
    }

    suspend fun saveTextFile(parent: File, fileName: String, content: String): File? = withContext(Dispatchers.IO) {
        val clean = fileName.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_")
        if (clean.isEmpty()) return@withContext null
        val finalName = if (clean.contains('.')) clean else "$clean.txt"
        val target = File(parent, finalName)
        runCatching {
            target.writeText(content)
            target
        }.getOrNull()
    }

    suspend fun readTextFile(file: File): String? = withContext(Dispatchers.IO) {
        if (!file.exists() || file.isDirectory || file.length() > 512_000L) return@withContext null
        runCatching { file.readText() }.getOrNull()
    }

    suspend fun moveToRecycleBin(file: File): Boolean = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext false
        val id = UUID.randomUUID().toString()
        val storedName = "${id}_${file.name}"
        val dest = File(recycleDir, storedName)
        val size = computeSize(file)
        val moved = runCatching {
            if (file.renameTo(dest)) {
                true
            } else {
                file.copyRecursively(dest, overwrite = true) && file.deleteRecursively()
            }
        }.getOrDefault(false)
        if (moved) {
            val list = loadRecycleEntriesInternal().toMutableList()
            list.add(
                0,
                RecycleBinEntry(
                    id = id,
                    originalName = file.name,
                    originalPath = file.absolutePath,
                    storedFileName = storedName,
                    sizeBytes = size,
                    deletedAtMillis = System.currentTimeMillis(),
                    isDirectory = dest.isDirectory,
                )
            )
            saveRecycleEntriesInternal(list)
        }
        moved
    }

    suspend fun listRecycleBin(): List<RecycleBinEntry> = withContext(Dispatchers.IO) {
        loadRecycleEntriesInternal()
    }

    suspend fun restoreFromRecycleBin(entry: RecycleBinEntry): Boolean = withContext(Dispatchers.IO) {
        val stored = File(recycleDir, entry.storedFileName)
        if (!stored.exists()) return@withContext false
        val target = File(entry.originalPath)
        target.parentFile?.mkdirs()
        val restored = runCatching {
            if (stored.renameTo(target)) true
            else stored.copyRecursively(target, overwrite = true) && stored.deleteRecursively()
        }.getOrDefault(false)
        if (restored) {
            val updated = loadRecycleEntriesInternal().filterNot { it.id == entry.id }
            saveRecycleEntriesInternal(updated)
        }
        restored
    }

    suspend fun deletePermanently(entry: RecycleBinEntry): Boolean = withContext(Dispatchers.IO) {
        val stored = File(recycleDir, entry.storedFileName)
        val deleted = !stored.exists() || stored.deleteRecursively()
        if (deleted) {
            val updated = loadRecycleEntriesInternal().filterNot { it.id == entry.id }
            saveRecycleEntriesInternal(updated)
        }
        deleted
    }

    suspend fun emptyRecycleBin(): Boolean = withContext(Dispatchers.IO) {
        val list = loadRecycleEntriesInternal()
        list.forEach { entry ->
            File(recycleDir, entry.storedFileName).deleteRecursively()
        }
        saveRecycleEntriesInternal(emptyList())
        true
    }

    fun takePersistableReadPermission(uri: Uri) {
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Provider may not support persistable permissions.
        }
    }

    private fun computeSize(file: File): Long {
        if (!file.isDirectory) return file.length()
        return file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    private fun loadRecycleEntriesInternal(): List<RecycleBinEntry> {
        if (!recycleIndexFile.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(recycleIndexFile.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        RecycleBinEntry(
                            id = obj.getString("id"),
                            originalName = obj.getString("originalName"),
                            originalPath = obj.getString("originalPath"),
                            storedFileName = obj.getString("storedFileName"),
                            sizeBytes = obj.getLong("sizeBytes"),
                            deletedAtMillis = obj.getLong("deletedAtMillis"),
                            isDirectory = obj.getBoolean("isDirectory"),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveRecycleEntriesInternal(entries: List<RecycleBinEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("originalName", entry.originalName)
                    put("originalPath", entry.originalPath)
                    put("storedFileName", entry.storedFileName)
                    put("sizeBytes", entry.sizeBytes)
                    put("deletedAtMillis", entry.deletedAtMillis)
                    put("isDirectory", entry.isDirectory)
                }
            )
        }
        recycleIndexFile.writeText(arr.toString())
    }
}
