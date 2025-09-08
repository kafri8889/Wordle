package com.anafthdev.wordle.core.wordle

import android.net.Uri
import androidx.core.net.toUri

enum class WordleDifficulty {
    VeryEasy,
    Easy,
    Normal,
    Hard,
    VeryHard;

    val filteredFileName: String
        get() = when (this) {
            VeryEasy -> "n3_filtered.txt"
            Easy -> "n4_filtered.txt"
            Normal -> "n5_filtered.txt"
            Hard -> "n6_filtered.txt"
            VeryHard -> "n7_filtered.txt"
        }

    val unfilteredFileName: String
        get() = when (this) {
            VeryEasy -> "n3_unfiltered.txt"
            Easy -> "n4_unfiltered.txt"
            Normal -> "n5_unfiltered.txt"
            Hard -> "n6_unfiltered.txt"
            VeryHard -> "n7_unfiltered.txt"
        }

    val filteredUri: Uri
        get() = when (this) {
            VeryEasy -> "file:///android_asset/$filteredFileName"
            Easy -> "file:///android_asset/$filteredFileName"
            Normal -> "file:///android_asset/$filteredFileName"
            Hard -> "file:///android_asset/$filteredFileName"
            VeryHard -> "file:///android_asset/$filteredFileName"
        }.toUri()

    val unfilteredUri: Uri
        get() = when (this) {
            VeryEasy -> "file:///android_asset/$unfilteredFileName"
            Easy -> "file:///android_asset/$unfilteredFileName"
            Normal -> "file:///android_asset/$unfilteredFileName"
            Hard -> "file:///android_asset/$unfilteredFileName"
            VeryHard -> "file:///android_asset/$unfilteredFileName"
        }.toUri()
}
