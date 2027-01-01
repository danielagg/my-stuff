package com.tracker.features.backup.domain

interface BackupFileGateway {
    suspend fun readFromDocumentUri(uriString: String): Result<String>
    suspend fun writeToDocumentUri(uriString: String, content: String): Result<Unit>
    suspend fun findBackupInTree(treeUriString: String): String?
    suspend fun writeBackupInTree(treeUriString: String, fileName: String, content: String): Result<Unit>
    fun resolveFolderLabel(treeUriString: String): String
}
