package com.onestep.interviewapp.ui.navigation

import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.onestep.interviewapp.ui.details.DetailsScreen
import com.onestep.interviewapp.ui.search.SearchScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Search.route,
        modifier = modifier.safeDrawingPadding()
    ) {
        composable(Screen.Search.route) {
            SearchScreen(
                onRepositoryClick = { id, owner, repo ->
                    navController.navigate(Screen.Details.createRoute(id, owner, repo))
                }
            )
        }

        composable(
            route = Screen.Details.route,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("owner") { type = NavType.StringType },
                navArgument("repo") { type = NavType.StringType }
            )
        ) {
            DetailsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
