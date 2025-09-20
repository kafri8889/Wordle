package com.anafthdev.feature_wordle.ui.result

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.wordle.core.data.Destination
import com.anafthdev.wordle.core.theme.WordleTheme

@Composable
@Preview(showSystemUi = true)
private fun WordleResultScreenPreview() {
    WordleTheme {
        WordleResultScreenContent(
            state = WordleResultState(),
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordleResultScreen(
    viewModel: WordleResultViewModel,
    modifier: Modifier = Modifier,
    onNavigateTo: (Destination) -> Unit = {},
    onBack: () -> Unit = {}
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = onBack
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
        WordleResultScreenContent(
            state = state,
            modifier = modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
        )
    }

}

@Composable
private fun WordleResultScreenContent(
    state: WordleResultState,
    modifier: Modifier = Modifier
) {



}
