package com.homenote.app.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import com.homenote.app.data.NotesRepository

/**
 * Glance [ActionCallback] that toggles a note's completed state directly from the widget.
 */
class ToggleNoteDoneAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val noteId = parameters[NoteIdKey] ?: return
    NotesRepository.getInstance(context).toggleDone(noteId)
  }

  companion object {
    val NoteIdKey = ActionParameters.Key<String>("note_id")
  }
}
