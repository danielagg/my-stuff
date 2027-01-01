package com.tracker2027.core.storage

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.io.File

class JsonFileStore<T>(
    private val file: File,
    private val serializer: KSerializer<T>,
    private val defaultValue: () -> T,
    private val json: Json = DefaultJson
) {
    private val mutex = Mutex()

    suspend fun read(): T = mutex.withLock {
        withContext(Dispatchers.IO) {
            if (!file.exists()) return@withContext defaultValue()
            runCatching {
                val raw = file.readText(Charsets.UTF_8)
                if (raw.isBlank()) defaultValue() else json.decodeFromString(serializer, raw)
            }.getOrElse { defaultValue() }
        }
    }

    suspend fun write(value: T) = mutex.withLock {
        withContext(Dispatchers.IO) {
            file.parentFile?.mkdirs()
            val encoded = json.encodeToString(serializer, value)
            val tempFile = File(file.parentFile, "${file.name}.tmp")
            tempFile.writeText(encoded, Charsets.UTF_8)
            if (!tempFile.renameTo(file)) {
                file.writeText(encoded, Charsets.UTF_8)
                tempFile.delete()
            }
        }
    }

    companion object {
        val DefaultJson: Json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = true
        }
    }
}
