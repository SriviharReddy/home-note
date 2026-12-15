package com.homenote.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.semantics.testTag
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.homenote.app.R
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem

/**
 * Pure Glance composable rendering active notes as floating pastel pills over a transparent
 * widget canvas with tap-to-edit on the note body, a dedicated mark-done button, and a '+' FAB.
 */
@Composable
fun HomeNoteWidgetContent(
  notes: List<NoteItem>,
  size: DpSize,
  onAddClick: Action,
  onEditNote: (String) -> Action,
  onDoneNote: (String) -> Action,
) {
  val activeNotes = notes.filterNot { it.isDone }
  val isCompact = size.width < 170.dp || size.height < 130.dp

  Box(
    modifier = GlanceModifier.fillMaxSize(),
    contentAlignment = Alignment.BottomEnd,
  ) {
    if (activeNotes.isEmpty()) {
      Box(
        modifier = GlanceModifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        EmptyWidgetPill(onAddClick = onAddClick)
      }
    } else {
      LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
        items(items = activeNotes, itemId = { it.id.hashCode().toLong() }) { note ->
          WidgetNotePill(
            note = note,
            maxLines = if (isCompact) 2 else 3,
            onEdit = onEditNote(note.id),
            onDone = onDoneNote(note.id),
          )
        }
        item(itemId = -1L) {
          // Leave scroll clearance so the final note can scroll above the bottom-right '+' button.
          Spacer(GlanceModifier.height(48.dp))
        }
      }
    }

    Box(modifier = GlanceModifier.padding(2.dp)) {
      Box(
        modifier =
          GlanceModifier.size(40.dp)
            .cornerRadius(20.dp)
            .background(GlanceTheme.colors.primaryContainer)
            .clickable(onAddClick)
            .semantics {
              testTag = WidgetTags.ADD_BUTTON
              contentDescription = "Add note"
            },
        contentAlignment = Alignment.Center,
      ) {
        Image(
          provider = ImageProvider(R.drawable.ic_add_note),
          contentDescription = "Add note",
          modifier = GlanceModifier.size(20.dp),
          colorFilter = ColorFilter.tint(GlanceTheme.colors.onPrimaryContainer),
        )
      }
    }
  }
}

@Composable
private fun WidgetNotePill(
  note: NoteItem,
  maxLines: Int,
  onEdit: Action,
  onDone: Action,
) {
  val noteColor = note.color
  val inkColor = Color(noteColor.onContainerHex)

  Box(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
    Row(
      modifier =
        GlanceModifier.fillMaxWidth()
          .background(ImageProvider(noteColor.pillDrawableRes))
          .cornerRadius(24.dp)
          .padding(start = 16.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          GlanceModifier.defaultWeight()
            .clickable(onEdit)
            .padding(vertical = 6.dp)
            .semantics {
              testTag = WidgetTags.noteText(note.id)
              contentDescription = "Edit note"
            },
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = note.text,
          maxLines = maxLines,
          style =
            TextStyle(
              color = ColorProvider(inkColor),
              fontSize = 14.sp,
              fontWeight = FontWeight.Normal,
            ),
        )
      }

      Spacer(GlanceModifier.width(4.dp))

      Box(
        modifier =
          GlanceModifier.size(32.dp)
            .cornerRadius(16.dp)
            .clickable(onDone)
            .semantics {
              testTag = WidgetTags.noteDoneButton(note.id)
              contentDescription = "Mark note as done"
            },
        contentAlignment = Alignment.Center,
      ) {
        Image(
          provider = ImageProvider(R.drawable.ic_note_unchecked),
          contentDescription = "Mark note as done",
          modifier = GlanceModifier.size(18.dp),
          colorFilter = ColorFilter.tint(ColorProvider(inkColor.copy(alpha = 0.7f))),
        )
      }
    }
  }
}

@Composable
private fun EmptyWidgetPill(onAddClick: Action) {
  Row(
    modifier =
      GlanceModifier.background(ImageProvider(NoteColor.CLOUD.pillDrawableRes))
        .cornerRadius(24.dp)
        .clickable(onAddClick)
        .padding(horizontal = 16.dp, vertical = 10.dp)
        .semantics { testTag = WidgetTags.EMPTY_STATE },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "Tap + to add a note",
      style =
        TextStyle(
          color = ColorProvider(Color(NoteColor.CLOUD.onContainerHex)),
          fontSize = 13.sp,
          fontWeight = FontWeight.Medium,
        ),
    )
  }
}

object WidgetTags {
  const val ADD_BUTTON = "widget_add_button"
  const val EMPTY_STATE = "widget_empty_state"

  fun noteText(id: String): String = "widget_note_text_$id"

  fun noteDoneButton(id: String): String = "widget_note_done_$id"
}
