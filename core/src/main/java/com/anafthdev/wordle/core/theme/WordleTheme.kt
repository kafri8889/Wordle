package com.anafthdev.wordle.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class WordleColorScheme(
    val statusCorrect: Color = Color(0xFF6AAA64),
    val statusPresent: Color = Color(0xFFC9B458),
    val statusAbsent: Color = Color(0xFF787C7E),
    val badgeColor: Color = Color(0xffc7cde8),
    val onBadgeColor: Color = Color(0xff311b6a),
)

object WordleTheme {

    val colorScheme: WordleColorScheme
        @Composable @ReadOnlyComposable get() = LocalWordleColorScheme.current

}

val LocalWordleColorScheme = staticCompositionLocalOf { WordleColorScheme() }
