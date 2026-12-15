package com.homenote.app.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceTheme
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.assertHasClickAction
import androidx.glance.testing.unit.assertHasContentDescriptionEqualTo
import androidx.glance.testing.unit.hasTestTag
import androidx.glance.testing.unit.hasText
import com.homenote.app.QuickAddNoteActivity
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem
import org.junit.Test

class HomeNoteWidgetContentTest {

  @Test
  fun emptyOrAllCompleted_showsEmptyPillAndBottomRightAddButton() = runGlanceAppWidgetUnitTest {
    val notes = listOf(NoteItem(id = "done-1", text = "Completed task", isDone = true))
    setAppWidgetSize(DpSize(220.dp, 160.dp))

    provideComposable {
      GlanceTheme {
        HomeNoteWidgetContent(
          notes = notes,
          size = DpSize(220.dp, 160.dp),
          onAddClick = actionStartActivity<QuickAddNoteActivity>(),
          onEditNote = { id ->
            actionStartActivity<QuickAddNoteActivity>(
              actionParametersOf(QuickAddNoteActivity.NoteIdParam to id)
            )
          },
          onDoneNote = { id ->
            actionRunCallback<ToggleNoteDoneAction>(
              actionParametersOf(ToggleNoteDoneAction.NoteIdKey to id)
            )
          },
        )
      }
    }

    onNode(hasText("Completed task")).assertDoesNotExist()
    onNode(hasText("Tap + to add a note")).assertExists()
    onNode(hasTestTag(WidgetTags.ADD_BUTTON))
      .assertExists()
      .assertHasClickAction()
      .assertHasContentDescriptionEqualTo("Add note")
  }

  @Test
  fun populatedList_hasEditTapOnTextAndDoneButtonOnPill() = runGlanceAppWidgetUnitTest {
    val notes =
      listOf(
        NoteItem(id = "1", text = "Call 2222 for name change", isDone = false, colorKey = NoteColor.BUTTER.key),
        NoteItem(id = "2", text = "Background check lilly", isDone = false, colorKey = NoteColor.MINT.key),
        NoteItem(id = "3", text = "Already finished", isDone = true, colorKey = NoteColor.SKY.key),
      )
    val size = DpSize(220.dp, 180.dp)
    setAppWidgetSize(size)

    provideComposable {
      GlanceTheme {
        HomeNoteWidgetContent(
          notes = notes,
          size = size,
          onAddClick = actionStartActivity<QuickAddNoteActivity>(),
          onEditNote = { id ->
            actionStartActivity<QuickAddNoteActivity>(
              actionParametersOf(QuickAddNoteActivity.NoteIdParam to id)
            )
          },
          onDoneNote = { id ->
            actionRunCallback<ToggleNoteDoneAction>(
              actionParametersOf(ToggleNoteDoneAction.NoteIdKey to id)
            )
          },
        )
      }
    }

    onNode(hasText("Call 2222 for name change")).assertExists()
    onNode(hasText("Background check lilly")).assertExists()
    onNode(hasText("Already finished")).assertDoesNotExist()

    onNode(hasTestTag(WidgetTags.noteText("1")))
      .assertExists()
      .assertHasClickAction()
      .assertHasContentDescriptionEqualTo("Edit note")

    onNode(hasTestTag(WidgetTags.noteDoneButton("1")))
      .assertExists()
      .assertHasClickAction()
      .assertHasContentDescriptionEqualTo("Mark note as done")

    onNode(hasTestTag(WidgetTags.noteText("2")))
      .assertExists()
      .assertHasClickAction()
      .assertHasContentDescriptionEqualTo("Edit note")

    onNode(hasTestTag(WidgetTags.noteDoneButton("2")))
      .assertExists()
      .assertHasClickAction()
      .assertHasContentDescriptionEqualTo("Mark note as done")
  }

  @Test
  fun compactSize_rendersWithoutError() = runGlanceAppWidgetUnitTest {
    val notes = listOf(NoteItem(id = "1", text = "Compact note", colorKey = NoteColor.SKY.key))
    val compactSize = DpSize(120.dp, 90.dp)
    setAppWidgetSize(compactSize)

    provideComposable {
      GlanceTheme {
        HomeNoteWidgetContent(
          notes = notes,
          size = compactSize,
          onAddClick = actionStartActivity<QuickAddNoteActivity>(),
          onEditNote = { id ->
            actionStartActivity<QuickAddNoteActivity>(
              actionParametersOf(QuickAddNoteActivity.NoteIdParam to id)
            )
          },
          onDoneNote = { id ->
            actionRunCallback<ToggleNoteDoneAction>(
              actionParametersOf(ToggleNoteDoneAction.NoteIdKey to id)
            )
          },
        )
      }
    }

    onNode(hasTestTag(WidgetTags.ADD_BUTTON)).assertExists().assertHasClickAction()
    onNode(hasText("Compact note")).assertExists()
  }
}
