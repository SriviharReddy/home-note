package com.homenote.app.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import com.homenote.app.QuickAddNoteActivity
import com.homenote.app.data.NotesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Space-efficient Glance home screen widget displaying active notes as floating pastel pills:
 * tapping a note opens edit mode, tapping the circle button marks it done, and '+' adds a note.
 */
class HomeNoteWidget : GlanceAppWidget() {

  override val sizeMode: SizeMode = SizeMode.Exact

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val repository = NotesRepository.getInstance(context)
    val initialNotes = withContext(Dispatchers.IO) { repository.getNotes() }

    provideContent {
      val notes by repository.notes.collectAsState(initial = initialNotes)
      GlanceTheme {
        HomeNoteWidgetContent(
          notes = notes,
          size = LocalSize.current,
          onAddClick = actionStartActivity<QuickAddNoteActivity>(),
          onEditNote = { noteId ->
            actionStartActivity<QuickAddNoteActivity>(
              actionParametersOf(QuickAddNoteActivity.NoteIdParam to noteId)
            )
          },
          onDoneNote = { noteId ->
            actionRunCallback<ToggleNoteDoneAction>(
              actionParametersOf(ToggleNoteDoneAction.NoteIdKey to noteId)
            )
          },
        )
      }
    }
  }

  companion object {
    suspend fun updateAllWidgets(context: Context) {
      HomeNoteWidget().updateAll(context)
    }
  }
}
