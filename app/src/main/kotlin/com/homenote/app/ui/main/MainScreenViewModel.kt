package com.homenote.app.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem
import com.homenote.app.data.NotesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainScreenViewModel(private val repository: NotesRepository) : ViewModel() {

  val uiState: StateFlow<MainScreenUiState> =
    repository.notes
      .map<List<NoteItem>, MainScreenUiState> { notes ->
        MainScreenUiState.Success(
          activeNotes = notes.filterNot { it.isDone },
          completedNotes = notes.filter { it.isDone },
        )
      }
      .catch { emit(MainScreenUiState.Error(it)) }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MainScreenUiState.Loading)

  fun addNote(text: String, color: NoteColor = NoteColor.DEFAULT) {
    viewModelScope.launch { repository.addNote(text, color) }
  }

  fun toggleDone(noteId: String) {
    viewModelScope.launch { repository.toggleDone(noteId) }
  }

  fun updateNote(noteId: String, newText: String, color: NoteColor? = null) {
    viewModelScope.launch { repository.updateNote(noteId, newText, color) }
  }

  fun deleteNote(noteId: String) {
    viewModelScope.launch { repository.deleteNote(noteId) }
  }

  fun clearDoneNotes() {
    viewModelScope.launch { repository.clearDoneNotes() }
  }
}

sealed interface MainScreenUiState {
  data object Loading : MainScreenUiState

  data class Error(val throwable: Throwable) : MainScreenUiState

  data class Success(
    val activeNotes: List<NoteItem>,
    val completedNotes: List<NoteItem>,
  ) : MainScreenUiState
}
