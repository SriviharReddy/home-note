package com.homenote.app.data

import kotlinx.serialization.Serializable

/**
 * Represents a single note displayed as a pastel pill on the widget and in the app.
 */
@Serializable
data class NoteItem(
  val id: String,
  val text: String,
  val isDone: Boolean = false,
  val colorKey: String = NoteColor.DEFAULT.key,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = createdAt,
) {
  val color: NoteColor
    get() = NoteColor.fromKey(colorKey)
}
