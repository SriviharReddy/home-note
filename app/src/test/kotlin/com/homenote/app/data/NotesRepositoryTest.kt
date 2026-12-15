package com.homenote.app.data

import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class NotesRepositoryTest {

  @get:Rule val tempFolder = TemporaryFolder()

  private fun createRepository(
    file: File = tempFolder.newFile("notes.json"),
    onChanged: () -> Unit = {},
  ): NotesRepository {
    var time = 1_000L
    var seq = 0
    return NotesRepository(
      storage = FileNotesStorage(file),
      onNotesChanged = { onChanged() },
      clock = { ++time },
      idGenerator = { "note-${++seq}" },
    )
  }

  @Test
  fun addNote_trimsTextSavesColorAndIgnoresBlank() = runTest {
    var notifyCount = 0
    val repo = createRepository(onChanged = { notifyCount++ })

    assertNull(repo.addNote("   "))
    assertEquals(0, notifyCount)

    val first = repo.addNote("  Buy milk  ", NoteColor.MINT)
    val second = repo.addNote("Call dentist", NoteColor.SKY)

    assertNotNull(first)
    assertNotNull(second)
    assertEquals("Buy milk", first!!.text)
    assertEquals(NoteColor.MINT, first.color)
    assertEquals(NoteColor.SKY, second!!.color)
    assertEquals(2, notifyCount)

    val all = repo.getNotes()
    assertEquals(listOf("Call dentist", "Buy milk"), all.map { it.text })
  }

  @Test
  fun toggleDone_movesCompletedNoteBelowActiveNotes() = runTest {
    var notifyCount = 0
    val repo = createRepository(onChanged = { notifyCount++ })

    val first = repo.addNote("First")!!
    val second = repo.addNote("Second")!!

    assertTrue(repo.toggleDone(second.id))
    assertFalse(repo.toggleDone("missing-id"))
    assertEquals(3, notifyCount)

    val notes = repo.getNotes()
    assertEquals(listOf(first.id, second.id), notes.map { it.id })
    assertFalse(notes[0].isDone)
    assertTrue(notes[1].isDone)
  }

  @Test
  fun updateDeleteAndClearDone_persistColorAcrossReloads() = runTest {
    val file = tempFolder.newFile("persisted.json")
    val repo = createRepository(file = file)

    val a = repo.addNote("Alpha", NoteColor.BUTTER)!!
    val b = repo.addNote("Beta", NoteColor.PEACH)!!
    val c = repo.addNote("Gamma", NoteColor.ROSE)!!

    assertTrue(repo.updateNote(a.id, "Alpha updated", NoteColor.LAVENDER))
    assertFalse(repo.updateNote(a.id, "   "))
    assertTrue(repo.toggleDone(b.id))
    assertTrue(repo.deleteNote(c.id))

    val reloaded = NotesRepository(storage = FileNotesStorage(file))
    val loadedNotes = reloaded.getNotes()
    assertEquals(listOf("Alpha updated", "Beta"), loadedNotes.map { it.text })
    assertEquals(listOf(NoteColor.LAVENDER, NoteColor.PEACH), loadedNotes.map { it.color })
    assertEquals(listOf(false, true), loadedNotes.map { it.isDone })

    val cleared = reloaded.clearDoneNotes()
    assertEquals(1, cleared)
    assertEquals(listOf("Alpha updated"), reloaded.getNotes().map { it.text })
  }
}
