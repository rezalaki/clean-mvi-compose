package com.rezalaki.cleanmvi

import android.util.Log
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.savedstate.SavedState
import com.rezalaki.cleanmvi.ui.screen.detail.DetailScreen
import com.rezalaki.cleanmvi.ui.screen.home.HomeScreen
import com.rezalaki.cleanmvi.ui.screen.settings.SettingsScreen
import com.rezalaki.cleanmvi.util.Constants
import kotlinx.serialization.Serializable

private object Route {
    @Serializable
    object Home

    @Serializable
    object Settings

    @Serializable
    data class Detail(val bookId: Int)
}

@Composable
fun NavigationGraph(innerPadding: PaddingValues) {
    val navController = rememberNavController()
    navController.addOnDestinationChangedListener { controller, destination: NavDestination, arguments: SavedState? ->
        Log.d(Constants.TAG_ROUTING, "Route: ${destination.route} | Args: ${arguments.toString()}");
    }
    NavHost(
        modifier = Modifier.padding(innerPadding),
        navController = navController,
        startDestination = Route.Home
    ) {
        composable<Route.Home> {
            HomeScreen(
                goToDetailScreen = { bookId ->
                    navController.navigate(
                        Route.Detail(bookId)
                    )
                },
                goToSettings = {
                    navController.navigate(
                        Route.Settings
                    )
                }
            )
        }

        composable<Route.Settings> {
            SettingsScreen(
                onBackPressed = navController::popBackStack,
            )
        }

        composable<Route.Detail>(
            enterTransition = {
                slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(300)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(300)
                )
            }
        ) {
            val args = it.toRoute<Route.Detail>()
            DetailScreen(
                bookId = args.bookId,
                backPressed = {
                    navController.popBackStack()
                }
            )
        }

    }
}