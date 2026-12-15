package com.homenote.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.glance.action.ActionParameters
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NotesRepository
import com.homenote.app.ui.components.NoteColorPicker
import com.homenote.app.ui.theme.HomeNoteTheme
import kotlinx.coroutines.launch

/**
 * Lightweight translucent dialog activity launched from the widget's '+' button or by tapping
 * a note pill to edit it without leaving the home screen.
 */
class QuickAddNoteActivity : ComponentActivity() {

  private var activeNoteIdState by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    activeNoteIdState = intent?.getStringExtra(EXTRA_NOTE_ID)
    val repository = NotesRepository.getInstance(applicationContext)

    setContent {
      HomeNoteTheme {
        val scope = rememberCoroutineScope()
        val editNoteId = activeNoteIdState
        var isSaving by remember { mutableStateOf(false) }
        var initialText by remember(editNoteId) { mutableStateOf("") }
        var initialColor by remember(editNoteId) { mutableStateOf(NoteColor.DEFAULT) }
        var isLoaded by remember(editNoteId) { mutableStateOf(editNoteId == null) }

        LaunchedEffect(editNoteId) {
          if (editNoteId != null) {
            val existing = repository.getNotes().firstOrNull { it.id == editNoteId }
            if (existing != null) {
              initialText = existing.text
              initialColor = existing.color
            }
            isLoaded = true
          }
        }

        if (isLoaded) {
          QuickNoteDialogContent(
            isEditing = editNoteId != null,
            initialText = initialText,
            initialColor = initialColor,
            isSaving = isSaving,
            onDismiss = { finish() },
            onOpenAllNotes = {
              startActivity(Intent(this@QuickAddNoteActivity, MainActivity::class.java))
              finish()
            },
            onDelete =
              if (editNoteId != null) {
                {
                  if (!isSaving) {
                    isSaving = true
                    scope.launch {
                      repository.deleteNote(editNoteId)
                      finish()
                    }
                  }
                }
              } else {
                null
              },
            onSave = { text, color ->
              if (!isSaving && text.isNotBlank()) {
                isSaving = true
                scope.launch {
                  if (editNoteId != null) {
                    repository.updateNote(editNoteId, text, color)
                  } else {
                    repository.addNote(text, color)
                  }
                  finish()
                }
              }
            },
          )
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    activeNoteIdState = intent.getStringExtra(EXTRA_NOTE_ID)
  }

  companion object {
    const val EXTRA_NOTE_ID = "note_id"
    val NoteIdParam = ActionParameters.Key<String>(EXTRA_NOTE_ID)
  }
}

@Composable
private fun QuickNoteDialogContent(
  isEditing: Boolean,
  initialText: String,
  initialColor: NoteColor,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onOpenAllNotes: () -> Unit,
  onDelete: (() -> Unit)?,
  onSave: (String, NoteColor) -> Unit,
) {
  var textValue by remember(initialText) {
    mutableStateOf(
      TextFieldValue(text = initialText, selection = TextRange(initialText.length))
    )
  }
  var selectedColor by remember(initialColor) { mutableStateOf(initialColor) }
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(Unit) { focusRequester.requestFocus() }

  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.35f))
        .imePadding()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onDismiss,
        ),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier =
        Modifier.padding(horizontal = 24.dp)
          .widthIn(max = 420.dp)
          .fillMaxWidth()
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = {},
          ),
      shape = RoundedCornerShape(24.dp),
      tonalElevation = 6.dp,
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (isEditing) "Edit note" else "New note",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (onDelete != null) {
            IconButton(
              onClick = onDelete,
              enabled = !isSaving,
              modifier = Modifier.size(32.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete note",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
          value = textValue,
          onValueChange = { textValue = it },
          modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
          placeholder = { Text("What needs to get done?") },
          maxLines = 4,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Sentences,
              imeAction = ImeAction.Done,
            ),
          keyboardActions =
            KeyboardActions(onDone = { onSave(textValue.text, selectedColor) }),
        )
        Spacer(Modifier.height(14.dp))
        NoteColorPicker(
          selected = selectedColor,
          onSelect = { selectedColor = it },
        )
        Spacer(Modifier.height(16.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(onClick = onOpenAllNotes, enabled = !isSaving) { Text("All notes") }
          Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancel") }
            Button(
              onClick = { onSave(textValue.text, selectedColor) },
              enabled = !isSaving && textValue.text.isNotBlank(),
            ) {
              Text(if (isEditing) "Save" else "Add")
            }
          }
        }
      }
    }
  }
}
