package com.anafthdev.feature_wordle.ui.result

import android.os.Parcelable
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import java.io.Serial

@Parcelize
@Serializable
data class WordleResultState(
    val gameStatus: WordleGameStatus = WordleGameStatus.Playing,
): Parcelable
