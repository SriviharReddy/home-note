package com.homenote.app.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [com.homenote.app.ui.main.MainScreen]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  @Before
  fun setup() {
    composeTestRule.setContent {
      MainScreen(
        activeNotes = FAKE_ACTIVE_NOTES,
        completedNotes = FAKE_COMPLETED_NOTES,
        onAddNote = { _, _ -> },
        onToggleDone = {},
        onUpdateNote = { _, _, _ -> },
        onDeleteNote = {},
        onClearDone = {},
      )
    }
  }

  @Test
  fun notes_areDisplayed() {
    (FAKE_ACTIVE_NOTES + FAKE_COMPLETED_NOTES).forEach {
      composeTestRule.onNodeWithText(it.text).assertExists()
    }
  }
}

private val FAKE_ACTIVE_NOTES =
  listOf(
    NoteItem(id = "1", text = "Buy coffee", isDone = false, colorKey = NoteColor.BUTTER.key),
    NoteItem(id = "2", text = "Call bank", isDone = false, colorKey = NoteColor.MINT.key),
  )

private val FAKE_COMPLETED_NOTES =
  listOf(
    NoteItem(id = "3", text = "Send email", isDone = true, colorKey = NoteColor.SKY.key),
  )
