package com.anafthdev.wordle

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.anafthdev.feature_wordle.ui.result.WordleResultScreen
import com.anafthdev.feature_wordle.ui.wordle.WordleScreen
import com.anafthdev.wordle.core.data.Destination

//@Composable
//fun WordleNavigation(modifier: Modifier = Modifier) {
//
//    val backStack = rememberNavBackStack(Destination.Game)
//
//    NavDisplay(
//        backStack = backStack,
//        modifier = modifier,
//        onBack = { backStack.removeLastOrNull() },
//        entryDecorators = listOf(
//            rememberSceneSetupNavEntryDecorator(),
//            rememberSavedStateNavEntryDecorator(),
//            rememberViewModelStoreNavEntryDecorator(),
//        ),
//        entryProvider = entryProvider({
//            NavEntry(it) { Text(text = "Invalid Destination") }
//        }) {
//            entry<Destination.Game> { dest ->
//                WordleScreen(
//                    viewModel = hiltViewModel()
//                )
//            }
//        }
//    )
//
//}

@Composable
fun WordleNavigation(modifier: Modifier = Modifier) {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destination.Game,
        modifier = modifier
    ) {
        composable<Destination.Game> { entry ->
            WordleScreen(
                viewModel = hiltViewModel(entry)
            )
        }

        composable<Destination.GameResult> { entry ->
            WordleResultScreen(
                viewModel = hiltViewModel(entry),
                onBack = navController::navigateUp
            )
        }
    }

}
