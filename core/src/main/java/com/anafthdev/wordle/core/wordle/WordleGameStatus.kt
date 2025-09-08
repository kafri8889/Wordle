package com.anafthdev.wordle.core.wordle

enum class WordleGameStatus {
    Won,
    Lost,
    Playing;

    val isWon: Boolean
        get() = this == Won

    val isLost: Boolean
        get() = this == Lost

    val isPlaying: Boolean
        get() = this == Playing
}
