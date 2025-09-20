package com.anafthdev.feature_wordle.ui.wordle

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * @property hasSubmitted `true` jika user menekan tombol submit dan kata yg dimasukkan sedang divalidasi
 * @property isValidWord `true` jika kata yg dimasukkan adalah kata yg valid
 * @property hasSubmittedWord `true` jika kata yg dimasukkan sudah pernah dipakai
 */
@Immutable
@Parcelize
@Serializable
data class WordleState(
    val hasSubmitted: Boolean = false,
    val isValidWord: Boolean = false,
    val hasSubmittedWord: Boolean = false,
    val gameStatus: WordleGameStatus = WordleGameStatus.Playing
): Parcelable
