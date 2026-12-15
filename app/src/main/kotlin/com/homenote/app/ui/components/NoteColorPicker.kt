package com.homenote.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.homenote.app.data.NoteColor

/**
 * Horizontal row of selectable Material pastel swatches from [NoteColor].
 */
@Composable
fun NoteColorPicker(
  selected: NoteColor,
  onSelect: (NoteColor) -> Unit,
  modifier: Modifier = Modifier,
  swatchSize: Dp = 28.dp,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    NoteColor.entries.forEach { noteColor ->
      val isSelected = noteColor == selected
      val borderColor =
        if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Black.copy(alpha = 0.14f)

      Box(
        modifier =
          Modifier.size(swatchSize)
            .clip(CircleShape)
            .background(Color(noteColor.containerHex))
            .border(width = if (isSelected) 2.dp else 1.dp, color = borderColor, shape = CircleShape)
            .clickable { onSelect(noteColor) }
            .semantics { contentDescription = "${noteColor.label} color" },
        contentAlignment = Alignment.Center,
      ) {
        if (isSelected) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = Color(noteColor.onContainerHex),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}
