package com.tracker.features.backup.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.tracker.features.backup.domain.BackupFileGateway
import com.tracker.features.backup.domain.BackupSerializer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class SafBackupFileGateway(
    private val context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BackupFileGateway {

    override suspend fun readFromDocumentUri(uriString: String): Result<String> =
        withContext(ioDispatcher) {
            runCatching {
                val uri = Uri.parse(uriString)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                } ?: throw IOException("Unable to open file for reading.")
            }
        }

    override suspend fun writeToDocumentUri(uriString: String, content: String): Result<Unit> =
        withContext(ioDispatcher) {
            runCatching {
                val uri = Uri.parse(uriString)
                writeUtf8(uri, content)
            }
        }

    override suspend fun findBackupInTree(treeUriString: String): String? =
        withContext(ioDispatcher) {
            runCatching {
                val treeUri = Uri.parse(treeUriString)
                val childUri = findChildDocumentUri(treeUri, BackupSerializer.BACKUP_FILE_NAME)
                    ?: return@runCatching null
                context.contentResolver.openInputStream(childUri)?.use { stream ->
                    stream.bufferedReader(Charsets.UTF_8).readText()
                }
            }.getOrNull()
        }

    override suspend fun writeBackupInTree(
        treeUriString: String,
        fileName: String,
        content: String
    ): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            val treeUri = Uri.parse(treeUriString)
            val existingUri = findChildDocumentUri(treeUri, fileName)
            val targetUri = existingUri ?: createDocumentInTree(treeUri, fileName)
            writeUtf8(targetUri, content)
        }
    }

    override fun resolveFolderLabel(treeUriString: String): String =
        runCatching {
            val treeUri = Uri.parse(treeUriString)
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            when {
                docId.contains(":") -> {
                    val path = docId.substringAfter(":").trim('/')
                    if (path.isNotEmpty()) path else "Internal storage"
                }
                docId.isNotBlank() -> docId
                else -> "Selected folder"
            }
        }.getOrDefault("Selected folder")

    private fun findChildDocumentUri(treeUri: Uri, targetDisplayName: String): Uri? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        )

        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            if (idIndex < 0 || nameIndex < 0) return null
            while (cursor.moveToNext()) {
                val name = cursor.getString(nameIndex)
                if (name == targetDisplayName) {
                    val docId = cursor.getString(idIndex)
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                }
            }
        }
        return null
    }

    private fun createDocumentInTree(treeUri: Uri, fileName: String): Uri {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, treeDocId)
        return DocumentsContract.createDocument(
            context.contentResolver,
            parentDocUri,
            "application/json",
            fileName
        ) ?: throw IOException("Unable to create backup file in selected folder.")
    }

    private fun writeUtf8(uri: Uri, content: String) {
        val stream = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw IOException("Unable to open file for writing.")
        stream.use { out ->
            out.write(content.toByteArray(Charsets.UTF_8))
            out.flush()
        }
    }
}
