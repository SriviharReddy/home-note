package com.homenote.app.data

import android.content.Context
import com.homenote.app.widget.HomeNoteWidget
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Thread-safe repository for managing notes and syncing updates to all placed HomeNote widgets.
 */
class NotesRepository(
  private val storage: NotesStorage,
  private val onNotesChanged: suspend () -> Unit = {},
  private val clock: () -> Long = { System.currentTimeMillis() },
  private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) {
  private val mutex = Mutex()
  private val _notes = MutableStateFlow<List<NoteItem>>(emptyList())
  private var initialized = false

  /**
   * Emits the current sorted list of notes and all subsequent updates.
   */
  val notes: Flow<List<NoteItem>> = flow {
    ensureLoaded()
    emitAll(_notes)
  }

  /**
   * Returns the current sorted list of notes, loading from disk on first access.
   */
  suspend fun getNotes(): List<NoteItem> = ensureLoaded()

  /**
   * Adds a new active note with trimmed [text] and [color]. Blank inputs are ignored and return null.
   */
  suspend fun addNote(text: String, color: NoteColor = NoteColor.DEFAULT): NoteItem? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return null

    val now = clock()
    val newNote =
      NoteItem(
        id = idGenerator(),
        text = trimmed,
        isDone = false,
        colorKey = color.key,
        createdAt = now,
        updatedAt = now,
      )

    mutateAndPersist { current -> listOf(newNote) + current }
    return newNote
  }

  /**
   * Toggles the done state of the note matching [noteId]. Returns true if the note was found.
   */
  suspend fun toggleDone(noteId: String): Boolean {
    var found = false
    val now = clock()
    mutateAndPersist { current ->
      current.map { item ->
        if (item.id == noteId) {
          found = true
          item.copy(isDone = !item.isDone, updatedAt = now)
        } else {
          item
        }
      }
    }
    return found
  }

  /**
   * Updates the text (and optionally [color]) of an existing note matching [noteId]. Returns true if updated.
   */
  suspend fun updateNote(
    noteId: String,
    newText: String,
    color: NoteColor? = null,
  ): Boolean {
    val trimmed = newText.trim()
    if (trimmed.isEmpty()) return false

    var found = false
    val now = clock()
    mutateAndPersist { current ->
      current.map { item ->
        if (item.id == noteId) {
          found = true
          item.copy(
            text = trimmed,
            colorKey = color?.key ?: item.colorKey,
            updatedAt = now,
          )
        } else {
          item
        }
      }
    }
    return found
  }

  /**
   * Deletes the note matching [noteId]. Returns true if removed.
   */
  suspend fun deleteNote(noteId: String): Boolean {
    var removed = false
    mutateAndPersist { current ->
      val filtered = current.filterNot { it.id == noteId }
      removed = filtered.size != current.size
      filtered
    }
    return removed
  }

  /**
   * Removes all notes marked as done and returns how many were removed.
   */
  suspend fun clearDoneNotes(): Int {
    var removedCount = 0
    mutateAndPersist { current ->
      val remaining = current.filterNot { it.isDone }
      removedCount = current.size - remaining.size
      remaining
    }
    return removedCount
  }

  private suspend fun ensureLoaded(): List<NoteItem> =
    mutex.withLock {
      if (!initialized) {
        _notes.value = sortNotes(storage.load())
        initialized = true
      }
      _notes.value
    }

  private suspend fun mutateAndPersist(transform: (List<NoteItem>) -> List<NoteItem>) {
    var changed = false
    mutex.withLock {
      if (!initialized) {
        _notes.value = sortNotes(storage.load())
        initialized = true
      }
      val updated = sortNotes(transform(_notes.value))
      if (updated != _notes.value) {
        _notes.value = updated
        storage.save(updated)
        changed = true
      }
    }
    if (changed) {
      onNotesChanged()
    }
  }

  companion object {
    private const val NOTES_FILE_NAME = "home_notes.json"

    @Volatile private var instance: NotesRepository? = null

    fun getInstance(context: Context): NotesRepository {
      return instance
        ?: synchronized(this) {
          instance
            ?: run {
              val appContext = context.applicationContext
              val storage = FileNotesStorage(File(appContext.filesDir, NOTES_FILE_NAME))
              NotesRepository(
                  storage = storage,
                  onNotesChanged = { HomeNoteWidget.updateAllWidgets(appContext) },
                )
                .also { instance = it }
            }
        }
    }

    /**
     * Keeps active notes first (newest first) followed by completed notes (most recently updated first).
     */
    internal fun sortNotes(notes: List<NoteItem>): List<NoteItem> =
      notes.sortedWith(
        compareBy<NoteItem> { it.isDone }
          .thenByDescending { if (it.isDone) it.updatedAt else it.createdAt }
      )
  }
}
