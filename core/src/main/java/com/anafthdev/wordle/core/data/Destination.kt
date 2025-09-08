package com.anafthdev.wordle.core.data

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class Destination: NavKey {

    /**
     * Unknown destination
     */
    @Serializable
    data object Game : Destination()

}
