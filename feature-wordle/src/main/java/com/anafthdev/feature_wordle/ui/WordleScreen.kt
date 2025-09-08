package com.anafthdev.feature_wordle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.wordle.core.extension.toast
import com.anafthdev.wordle.core.theme.WordleTheme
import com.anafthdev.wordle.core.wordle.WordleBoard
import com.anafthdev.wordle.core.wordle.WordleBoardState
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import com.anafthdev.wordle.core.wordle.WordleKeyboard
import com.anafthdev.wordle.core.wordle.WordleKeyboardDefaults
import com.anafthdev.wordle.core.wordle.WordleKeyboardKey
import com.anafthdev.wordle.core.wordle.rememberWordleBoardState
import timber.log.Timber

@Composable
@Preview(showSystemUi = true)
private fun WordSearchScreenPreview() {
    WordleTheme {
        WordSearchScreenContent(
            state = WordleState(),
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Composable
fun WordleScreen(
    viewModel: WordleViewModel,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.start(context)
    }

    LaunchedEffect(state.gameStatus) {
        if (state.gameStatus.isWon) context.toast("MENANG WOIIIYYY!")
        if (state.gameStatus.isLost) context.toast("Cemen")
    }

    WordSearchScreenContent(
        state = state,
        boardState = viewModel.boardState,
        onSubmit = { viewModel.submit(context) },
        modifier = modifier
            .fillMaxSize()
    )

}

@Composable
private fun WordSearchScreenContent(
    state: WordleState,
    modifier: Modifier = Modifier,
    boardState: WordleBoardState = rememberWordleBoardState(),
    onSubmit: () -> Unit = {}
) {

    Scaffold(
        modifier = modifier
    ) { scaffoldPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .padding(scaffoldPadding)
                .padding(horizontal = 8.dp)
        ) {
            WordleBoard(
                state = boardState,
                modifier = Modifier
                    .fillMaxWidth()
            )

//            SubcomposeLayout { constraints ->
//                val measurables = subcompose(
//                    slotId = 0,
//                    content = {
//                        val allPadding = 4.dp.roundToPx() * 9
//                        val keyWidth = constraints.maxWidth
//                            .minus(allPadding)
//                            .div(10)
//
//                        WordleKeyboard(
//                            onKeyClick = {
//                                when (it) {
//                                    WordleKeyboardKey.Backspace -> boardState.delete()
//                                    else -> boardState.append(it.char)
//                                }
//                            },
//                            keySize = DpSize(keyWidth.toDp(), WordleKeyboardDefaults.KEY_MIN_HEIGHT),
//                            modifier = Modifier
//                                .fillMaxWidth()
//                        )
//                    }
//                )
//
//                val placeable = measurables[0].measure(constraints)
//                layout(placeable.width, placeable.height) {
//                    placeable.place(0, 0)
//                }
//            }

            BoxWithConstraints {
                val allPadding = 4.dp * 9
                val keyWidth = maxWidth
                    .minus(allPadding)
                    .div(10)

                WordleKeyboard(
                    onKeyClick = {
                        if (state.hasSubmitted || !state.gameStatus.isPlaying) return@WordleKeyboard

                        when (it) {
                            WordleKeyboardKey.Backspace -> boardState.delete()
                            else -> boardState.append(it.char)
                        }
                    },
                    keySize = DpSize(keyWidth, WordleKeyboardDefaults.KEY_MIN_HEIGHT),
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }

            SubmitButton(
                hasSubmittedWord = state.hasSubmittedWord,
                hasSubmitted = state.hasSubmitted,
                isValidWord = state.isValidWord,
                gameStatus = state.gameStatus,
                boardState = boardState,
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SubmitButton(
    isValidWord: Boolean,
    hasSubmitted: Boolean,
    hasSubmittedWord: Boolean,
    gameStatus: WordleGameStatus,
    boardState: WordleBoardState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {

    val canSubmit by remember { derivedStateOf { boardState.currentLineFilled } }

    Button(
        shape = MaterialTheme.shapes.small,
        enabled = canSubmit && isValidWord && !hasSubmitted && !hasSubmittedWord && gameStatus == WordleGameStatus.Playing,
        onClick = onClick,
        modifier = modifier
    ) {
        when {
            canSubmit && !isValidWord -> Text(text = "Invalid word")
            hasSubmittedWord -> Text(text = "Word udah pernah di submit")
            else -> Text(text = "Submit")
        }
    }
}
