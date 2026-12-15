package com.homenote.app.ui.main

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.homenote.app.R
import com.homenote.app.data.NoteColor
import com.homenote.app.data.NoteItem
import com.homenote.app.data.NotesRepository
import com.homenote.app.ui.components.NoteColorPicker
import com.homenote.app.ui.theme.HomeNoteTheme
import com.homenote.app.widget.HomeNoteWidgetReceiver

@Composable
fun MainScreen(
  onItemClick: (NavKey) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val viewModel: MainScreenViewModel = viewModel {
    MainScreenViewModel(NotesRepository.getInstance(context.applicationContext))
  }
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  val canPinWidget = remember(context) {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
      AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
  }

  val pinWidgetAction: (() -> Unit)? =
    if (canPinWidget) {
      {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          val manager = AppWidgetManager.getInstance(context)
          val provider = ComponentName(context, HomeNoteWidgetReceiver::class.java)
          val requested = manager.requestPinAppWidget(provider, null, null)
          if (!requested) {
            Toast.makeText(context, "Add Home Note from your launcher widget picker", Toast.LENGTH_SHORT).show()
          }
        }
      }
    } else {
      null
    }

  when (val state = uiState) {
    MainScreenUiState.Loading -> {
      Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
    is MainScreenUiState.Success -> {
      MainScreen(
        activeNotes = state.activeNotes,
        completedNotes = state.completedNotes,
        onAddNote = viewModel::addNote,
        onToggleDone = viewModel::toggleDone,
        onUpdateNote = viewModel::updateNote,
        onDeleteNote = viewModel::deleteNote,
        onClearDone = viewModel::clearDoneNotes,
        onPinWidget = pinWidgetAction,
        modifier = modifier,
      )
    }
    is MainScreenUiState.Error -> {
      Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Text("Error loading notes: ${state.throwable.message}")
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
  activeNotes: List<NoteItem>,
  completedNotes: List<NoteItem>,
  onAddNote: (String, NoteColor) -> Unit,
  onToggleDone: (String) -> Unit,
  onUpdateNote: (String, String, NoteColor) -> Unit,
  onDeleteNote: (String) -> Unit,
  onClearDone: () -> Unit,
  onPinWidget: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var draftText by remember { mutableStateOf("") }
  var draftColor by remember { mutableStateOf(NoteColor.DEFAULT) }
  var editingNote by remember { mutableStateOf<NoteItem?>(null) }

  fun submitDraft() {
    val trimmed = draftText.trim()
    if (trimmed.isNotEmpty()) {
      onAddNote(trimmed, draftColor)
      draftText = ""
    }
  }

  Scaffold(
    modifier = modifier,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(stringResource(R.string.app_name))
            Text(
              text =
                when {
                  activeNotes.isEmpty() && completedNotes.isEmpty() -> "No notes yet"
                  activeNotes.isEmpty() -> "Widget clear · ${completedNotes.size} completed"
                  completedNotes.isEmpty() -> "${activeNotes.size} on widget"
                  else -> "${activeNotes.size} on widget · ${completedNotes.size} completed"
                },
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        actions = {
          if (completedNotes.isNotEmpty()) {
            TextButton(onClick = onClearDone) {
              Icon(
                imageVector = Icons.Outlined.DoneAll,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text("Clear done")
            }
          }
          if (onPinWidget != null) {
            IconButton(onClick = onPinWidget) {
              Icon(
                imageVector = Icons.Outlined.Widgets,
                contentDescription = "Add widget to home screen",
              )
            }
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OutlinedTextField(
            value = draftText,
            onValueChange = { draftText = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Add a quick note...") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
              ),
            keyboardActions = KeyboardActions(onDone = { submitDraft() }),
          )
          Spacer(Modifier.width(8.dp))
          FilledIconButton(
            onClick = ::submitDraft,
            enabled = draftText.isNotBlank(),
            modifier = Modifier.size(48.dp),
          ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add note")
          }
        }
        Spacer(Modifier.height(10.dp))
        NoteColorPicker(
          selected = draftColor,
          onSelect = { draftColor = it },
          swatchSize = 26.dp,
        )
      }

      if (activeNotes.isEmpty() && completedNotes.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize().padding(32.dp),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "Your widget checklist is empty",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = "Pick a pastel color and add a note above or from the widget.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (onPinWidget != null) {
              Spacer(Modifier.height(16.dp))
              OutlinedButton(onClick = onPinWidget) {
                Icon(
                  imageVector = Icons.Outlined.Widgets,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Add widget to home screen")
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(items = activeNotes, key = { it.id }) { note ->
            ActiveNoteRow(
              note = note,
              onToggle = { onToggleDone(note.id) },
              onEdit = { editingNote = note },
              onDelete = { onDeleteNote(note.id) },
            )
          }

          if (completedNotes.isNotEmpty()) {
            item(key = "completed_header") {
              Text(
                text = "Completed (${completedNotes.size}) · hidden from widget",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 4.dp),
              )
            }
            items(items = completedNotes, key = { it.id }) { note ->
              CompletedNoteRow(
                note = note,
                onToggle = { onToggleDone(note.id) },
                onEdit = { editingNote = note },
                onDelete = { onDeleteNote(note.id) },
              )
            }
          }
        }
      }
    }
  }

  editingNote?.let { note ->
    EditNoteDialog(
      initialText = note.text,
      initialColor = note.color,
      onDismiss = { editingNote = null },
      onSave = { updatedText, updatedColor ->
        onUpdateNote(note.id, updatedText, updatedColor)
        editingNote = null
      },
    )
  }
}

@Composable
private fun ActiveNoteRow(
  note: NoteItem,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  val containerColor = Color(note.color.containerHex)
  val contentColor = Color(note.color.onContainerHex)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = containerColor,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = false,
        onCheckedChange = { onToggle() },
        colors =
          CheckboxDefaults.colors(
            uncheckedColor = contentColor.copy(alpha = 0.7f),
            checkedColor = contentColor,
            checkmarkColor = containerColor,
          ),
      )
      Text(
        text = note.text,
        modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        style = MaterialTheme.typography.bodyLarge,
        color = contentColor,
      )
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete note",
          tint = contentColor.copy(alpha = 0.7f),
        )
      }
    }
  }
}

@Composable
private fun CompletedNoteRow(
  note: NoteItem,
  onToggle: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(checked = true, onCheckedChange = { onToggle() })
      Box(
        modifier =
          Modifier.size(10.dp).clip(CircleShape).background(Color(note.color.containerHex))
      )
      Spacer(Modifier.width(8.dp))
      Text(
        text = note.text,
        modifier = Modifier.weight(1f).padding(end = 4.dp),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        style =
          MaterialTheme.typography.bodyMedium.copy(
            textDecoration = TextDecoration.LineThrough
          ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete note",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun EditNoteDialog(
  initialText: String,
  initialColor: NoteColor,
  onDismiss: () -> Unit,
  onSave: (String, NoteColor) -> Unit,
) {
  var text by remember(initialText) { mutableStateOf(initialText) }
  var selectedColor by remember(initialColor) { mutableStateOf(initialColor) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Edit note") },
    text = {
      Column {
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          modifier = Modifier.fillMaxWidth(),
          maxLines = 4,
          keyboardOptions =
            KeyboardOptions(
              capitalization = KeyboardCapitalization.Sentences,
              imeAction = ImeAction.Done,
            ),
          keyboardActions =
            KeyboardActions(
              onDone = {
                if (text.isNotBlank()) onSave(text, selectedColor)
              }
            ),
        )
        Spacer(Modifier.height(14.dp))
        NoteColorPicker(
          selected = selectedColor,
          onSelect = { selectedColor = it },
          swatchSize = 24.dp,
        )
      }
    },
    confirmButton = {
      Button(onClick = { onSave(text, selectedColor) }, enabled = text.isNotBlank()) { Text("Save") }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MainScreenPreview() {
  HomeNoteTheme {
    MainScreen(
      activeNotes =
        listOf(
          NoteItem(id = "1", text = "Call 2222 for name change", colorKey = NoteColor.BUTTER.key),
          NoteItem(id = "2", text = "Background check lilly", colorKey = NoteColor.MINT.key),
          NoteItem(id = "3", text = "Impact statement my performance", colorKey = NoteColor.SKY.key),
        ),
      completedNotes =
        listOf(
          NoteItem(id = "4", text = "Send project update", isDone = true, colorKey = NoteColor.LAVENDER.key),
        ),
      onAddNote = { _, _ -> },
      onToggleDone = {},
      onUpdateNote = { _, _, _ -> },
      onDeleteNote = {},
      onClearDone = {},
      onPinWidget = {},
    )
  }
}
