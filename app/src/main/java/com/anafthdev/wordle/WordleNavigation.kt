package com.anafthdev.wordle

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.anafthdev.feature_wordle.ui.WordleScreen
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
        composable<Destination.Game> {
            WordleScreen(
                viewModel = hiltViewModel()
            )
        }
    }

}
