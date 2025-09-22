package com.anafthdev.feature_wordle.ui.wordle

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.wordle.core.BuildConfig
import com.anafthdev.wordle.core.R
import com.anafthdev.wordle.core.data.Destination
import com.anafthdev.wordle.core.theme.WordleTheme
import com.anafthdev.wordle.core.wordle.WordleBoard
import com.anafthdev.wordle.core.wordle.WordleBoardState
import com.anafthdev.wordle.core.wordle.WordleCellStatus
import com.anafthdev.wordle.core.wordle.WordleGameStatus
import com.anafthdev.wordle.core.wordle.WordleKeyboard
import com.anafthdev.wordle.core.wordle.WordleKeyboardDefaults
import com.anafthdev.wordle.core.wordle.WordleKeyboardKey
import com.anafthdev.wordle.core.wordle.WordleKeyboardState
import com.anafthdev.wordle.core.wordle.WordlePowerUp
import com.anafthdev.wordle.core.wordle.rememberWordleBoardState
import com.anafthdev.wordle.core.wordle.rememberWordleKeyboardState
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.compose_util.BannerAd

@Composable
@Preview(
    showSystemUi = false, device = "spec:width=360dp,height=640dp,dpi=240",
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
private fun WordSearchScreenPreview() {

    val boardState = rememberWordleBoardState()
    
    LaunchedEffect(Unit) {
        boardState.initialize(6, 5)
    }

    WordleTheme {
        WordSearchScreenContent(
            state = WordleState(),
            boardState = boardState,
            keyboardState = rememberWordleKeyboardState(),
            onSubmit = {},
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Composable
fun WordleScreen(
    viewModel: WordleViewModel,
    modifier: Modifier = Modifier,
    onNavigateTo: (Destination) -> Unit = {}
) {

    val context = LocalContext.current

    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.start(context)
    }

    LaunchedEffect(state.gameStatus) {
        onNavigateTo(Destination.GameResult(state.gameStatus))
    }

    WordSearchScreenContent(
        state = state,
        boardState = viewModel.boardState,
        keyboardState = viewModel.keyboardState,
        onSubmit = { viewModel.submit(context) },
        modifier = modifier
            .fillMaxSize()
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WordSearchScreenContent(
    state: WordleState,
    modifier: Modifier = Modifier,
    boardState: WordleBoardState = rememberWordleBoardState(),
    keyboardState: WordleKeyboardState = rememberWordleKeyboardState(),
    onNavigationIconClicked: () -> Unit = {},
    onSubmit: () -> Unit = {}
) {

    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    val adView = remember(context) {
        val bannerAdId = context.getString(
            if (BuildConfig.DEBUG) {
                R.string.ads_banner_test_id
            } else R.string.ads_banner_id
        )

        AdView(context).apply {
            adUnitId = bannerAdId
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, 360))
        }
    }

    LaunchedEffect(isPreview) {
        if (!isPreview) {
            val adRequest = AdRequest.Builder().build()
            adView.loadAd(adRequest)
        }
    }

    DisposableEffect(Unit) {
        // Destroy the AdView to prevent memory leaks when the screen is disposed.
        onDispose { adView.destroy() }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = onNavigationIconClicked
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null
                        )
                    }
                }
            )
        }
    ) { scaffoldPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp)
            ) {
                WordleBoard(
                    state = boardState,
                    onCellReveal = { cellData ->
                        cellData.value?.let { c ->
                            WordleKeyboardKey.fromChar(c)?.let { key ->
                                val prev = keyboardState[key] ?: WordleCellStatus.EmptyOrFilled
                                keyboardState[key] =
                                    keyboardState.mergeStatus(prev, cellData.status)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                )

                WordlePowerUp(
                    modifier = Modifier
                        .fillMaxWidth()
                )

                BoxWithConstraints {
                    val allPadding = 4.dp * 9
                    val keyWidth = maxWidth
                        .minus(allPadding)
                        .div(10)

                    WordleKeyboard(
                        state = keyboardState,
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

                Spacer(Modifier.weight(1f))

                Spacer(Modifier.padding(bottom = 54.dp))
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .zIndex(1f)
            ) {
                BannerAd(
                    adView = adView,
                    modifier = Modifier
                        .fillMaxWidth()
                )
            }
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
