package com.anafthdev.wordle.core.data

import androidx.navigation3.runtime.NavKey
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import kotlinx.serialization.Serializable

@Serializable
//sealed class Destination: NavKey {
sealed class Destination {

    /**
     * Unknown destination
     */
    @Serializable
    data object Game : Destination()

    /**
     * Unknown destination
     */
    @Serializable
    data class GameResult(
        val gameStatus: WordleGameStatus
    ) : Destination()

}
