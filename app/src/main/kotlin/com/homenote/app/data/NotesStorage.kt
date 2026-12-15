package com.homenote.app.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Persistence abstraction for reading and writing [NoteItem] lists.
 */
interface NotesStorage {
  suspend fun load(): List<NoteItem>

  suspend fun save(notes: List<NoteItem>)
}

/**
 * JSON file-backed implementation of [NotesStorage] using atomic temp-file replacement.
 */
class FileNotesStorage(
  private val file: File,
  private val json: Json = DefaultNotesJson,
) : NotesStorage {

  override suspend fun load(): List<NoteItem> =
    withContext(Dispatchers.IO) {
      if (!file.exists()) return@withContext emptyList()
      val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
      if (raw.isBlank()) return@withContext emptyList()
      runCatching { json.decodeFromString<List<NoteItem>>(raw) }.getOrDefault(emptyList())
    }

  override suspend fun save(notes: List<NoteItem>) {
    withContext(Dispatchers.IO) {
      file.parentFile?.mkdirs()
      val tmpFile = File(file.parentFile, "${file.name}.tmp")
      tmpFile.writeText(json.encodeToString(notes), Charsets.UTF_8)
      try {
        Files.move(tmpFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
      } catch (_: Exception) {
        tmpFile.copyTo(file, overwrite = true)
        tmpFile.delete()
      }
    }
  }

  companion object {
    val DefaultNotesJson: Json = Json {
      ignoreUnknownKeys = true
      encodeDefaults = true
    }
  }
}
