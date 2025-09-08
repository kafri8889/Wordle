package com.anafthdev.wordle.core.wordle

import android.content.Context

class WordleGame() {

    /**
     * Sesi game saat ini
     */
    private var currentSession: WordleSession? = null


    fun start(
        context: Context,
        difficulty: WordleDifficulty
    ) {
        currentSession = WordleSession().apply {
            createSession(context, difficulty)
        }
    }

    fun isValidWord(word: String): Boolean {
        return currentSession?.isValidWord(word) ?: false
    }

    fun submit(word: String): List<WordleCellStatus> = currentSession?.submit(word) ?: emptyList()

    /**
     * Check if user has submit the word or not
     *
     * @return `true` if user has submit the word, `false` otherwise
     */
    fun hasSubmit(word: String): Boolean = currentSession?.hasSubmit(word) ?: false

}
