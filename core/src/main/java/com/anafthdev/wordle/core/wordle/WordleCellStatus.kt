package com.anafthdev.wordle.core.wordle

enum class WordleCellStatus {

    /**
     * When char not entered or entered
     */
    EmptyOrFilled,

    /**
     * The next cell that will receive input from the user.
     * Visually highlighted to indicate focus.
     */
    Active,

    /**
     * Char not in target word
     */
    Absent,

    /**
     * Char in target word but not in correct position
     */
    Present,

    /**
     * Char in target word and in correct position
     */
    Correct
}
