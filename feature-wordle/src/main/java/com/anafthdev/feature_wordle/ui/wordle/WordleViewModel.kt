package com.anafthdev.feature_wordle.ui.wordle

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.anafthdev.wordle.core.base.BaseViewModel
import com.anafthdev.wordle.core.common.Haptics.playRowWaveform
import com.anafthdev.wordle.core.data.Destination
import com.anafthdev.wordle.core.wordle.WordleBoardState
import com.anafthdev.wordle.core.wordle.WordleCellStatus
import com.anafthdev.wordle.core.wordle.WordleDifficulty
import com.anafthdev.wordle.core.wordle.WordleGame
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import com.anafthdev.wordle.core.wordle.WordleKeyboardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WordleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<WordleState>(
    savedStateHandle = savedStateHandle,
    defaultState = WordleState()
) {

    private val wordleGame = WordleGame()

    val boardState = WordleBoardState()
    val keyboardState = WordleKeyboardState()

    init {
        boardState.initialize(6,5)
        boardState.setOnRowRevealListener { row, _ ->
            val allCorrect = (0 until boardState.columns).all { c ->
                val i = row * boardState.columns + c
                boardState.board[i].status == WordleCellStatus.Correct
            }

            if (allCorrect) {
                // Menang!
                updateState { copy(gameStatus = WordleGameStatus.Won) }
            } else if (row >= boardState.rows - 1) {
                // Kalah (habis percobaan)
                updateState { copy(gameStatus = WordleGameStatus.Lost) }
            } else boardState.moveToNextLine()
        }

        boardState.setOnCellChangedListener { _, _ ->
            val currentWord = boardState.getWordInCurrentRow()

            updateState {
                copy(
                    isValidWord = wordleGame.isValidWord(currentWord),
                    hasSubmittedWord = wordleGame.hasSubmit(currentWord)
                )
            }
        }
    }

    fun start(context: Context) {
        wordleGame.start(context, WordleDifficulty.Normal)
    }

    fun submit(context: Context) {
        updateState { copy(hasSubmitted = true) }

        val word = boardState.getWordInCurrentRow()
        val cellStatus = wordleGame.submit(word)

        boardState.updateCellStatus(boardState.currentActiveCellRow, cellStatus)

        playRowWaveform(context, count = boardState.columns, intervalMs = (128 * 1.5f).toLong())

        viewModelScope.launch {
            delay(256L * (boardState.columns + 1))
            updateState { copy(hasSubmitted = false) }
        }
    }


}
