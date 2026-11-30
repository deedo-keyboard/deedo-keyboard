package org.florisboard.lib.snygg.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.florisboard.lib.snygg.R

/**
 * DEEDO fonts, both under the SIL Open Font License 1.1 (see NOTICE-DEEDO.md):
 * Inter (iPhone-like UI font) for all key labels, Marhey Bold for the word DEEDO on the spacebar.
 * The font files are downloaded from github.com/google/fonts during the build.
 */
object DeedoFonts {
    val inter = FontFamily(Font(R.font.inter, FontWeight.Normal), Font(R.font.inter, FontWeight.Bold))
    val marhey = FontFamily(Font(R.font.marhey, FontWeight.Bold))
}
