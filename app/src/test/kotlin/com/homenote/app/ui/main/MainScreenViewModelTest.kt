package com.homenote.app.ui.main

import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem
import com.homenote.app.data.NotesRepository
import com.homenote.app.data.NotesStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun uiState_partitionsActiveAndCompletedNotesWithColors() = runTest {
    val storage = InMemoryNotesStorage()
    val repository = NotesRepository(storage = storage)
    val viewModel = MainScreenViewModel(repository)

    val initial = viewModel.uiState.first { it is MainScreenUiState.Success } as MainScreenUiState.Success
    assertEquals(0, initial.activeNotes.size)
    assertEquals(0, initial.completedNotes.size)

    viewModel.addNote("Pick up groceries", NoteColor.MINT)
    viewModel.addNote("Water plants", NoteColor.SKY)

    val afterAdd = viewModel.uiState.first {
      it is MainScreenUiState.Success && it.activeNotes.size == 2
    } as MainScreenUiState.Success
    assertEquals(NoteColor.SKY, afterAdd.activeNotes.first().color)

    val firstId = afterAdd.activeNotes.first().id
    viewModel.toggleDone(firstId)

    val afterToggle = viewModel.uiState.first {
      it is MainScreenUiState.Success && it.completedNotes.size == 1
    } as MainScreenUiState.Success
    assertEquals(1, afterToggle.activeNotes.size)
    assertEquals(1, afterToggle.completedNotes.size)

    viewModel.clearDoneNotes()
    val afterClear = viewModel.uiState.first {
      it is MainScreenUiState.Success && it.completedNotes.isEmpty()
    } as MainScreenUiState.Success
    assertTrue(afterClear.completedNotes.isEmpty())
    assertEquals(1, afterClear.activeNotes.size)
  }
}

private class InMemoryNotesStorage : NotesStorage {
  private var items: List<NoteItem> = emptyList()

  override suspend fun load(): List<NoteItem> = items

  override suspend fun save(notes: List<NoteItem>) {
    items = notes
  }
}
