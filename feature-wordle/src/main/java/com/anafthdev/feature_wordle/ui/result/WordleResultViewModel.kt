package com.anafthdev.feature_wordle.ui.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.anafthdev.wordle.core.base.BaseViewModel
import com.anafthdev.wordle.core.data.Destination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WordleResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<WordleResultState>(
    savedStateHandle = savedStateHandle,
    defaultState = WordleResultState()
) {

    private val gameResult = savedStateHandle.toRoute<Destination.GameResult>()

    init {

        viewModelScope.launch {
            updateState {
                copy(
                    gameStatus = gameResult.gameStatus
                )
            }
        }
    }

}
