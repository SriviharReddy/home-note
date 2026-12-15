package com.homenote.app.data

import androidx.annotation.DrawableRes
import com.homenote.app.R

/**
 * Predefined Material pastel palette for note pills on the widget and in the app.
 */
enum class NoteColor(
  val key: String,
  val label: String,
  val containerHex: Long,
  val onContainerHex: Long,
  @param:DrawableRes val pillDrawableRes: Int,
) {
  BUTTER(
    key = "butter",
    label = "Butter",
    containerHex = 0xFFFCE38A,
    onContainerHex = 0xFF1F1B0D,
    pillDrawableRes = R.drawable.bg_pill_butter,
  ),
  MINT(
    key = "mint",
    label = "Mint",
    containerHex = 0xFF5CECC6,
    onContainerHex = 0xFF0A201A,
    pillDrawableRes = R.drawable.bg_pill_mint,
  ),
  SKY(
    key = "sky",
    label = "Sky",
    containerHex = 0xFF72BAFA,
    onContainerHex = 0xFF0E1D2B,
    pillDrawableRes = R.drawable.bg_pill_sky,
  ),
  LAVENDER(
    key = "lavender",
    label = "Lavender",
    containerHex = 0xFFD4BBFF,
    onContainerHex = 0xFF211633,
    pillDrawableRes = R.drawable.bg_pill_lavender,
  ),
  PEACH(
    key = "peach",
    label = "Peach",
    containerHex = 0xFFFFBFA0,
    onContainerHex = 0xFF2B170D,
    pillDrawableRes = R.drawable.bg_pill_peach,
  ),
  ROSE(
    key = "rose",
    label = "Rose",
    containerHex = 0xFFFFB5CE,
    onContainerHex = 0xFF2C131D,
    pillDrawableRes = R.drawable.bg_pill_rose,
  ),
  SAGE(
    key = "sage",
    label = "Sage",
    containerHex = 0xFFBBE89B,
    onContainerHex = 0xFF16230D,
    pillDrawableRes = R.drawable.bg_pill_sage,
  ),
  CLOUD(
    key = "cloud",
    label = "Cloud",
    containerHex = 0xFFE1E6EE,
    onContainerHex = 0xFF1B1F24,
    pillDrawableRes = R.drawable.bg_pill_cloud,
  );

  companion object {
    val DEFAULT: NoteColor = BUTTER

    fun fromKey(key: String?): NoteColor =
      entries.firstOrNull { it.key == key } ?: DEFAULT
  }
}
