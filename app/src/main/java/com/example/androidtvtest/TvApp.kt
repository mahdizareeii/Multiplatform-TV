package com.example.androidtvtest

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.androidtvtest.ui.detail.MovieDetails
import com.example.androidtvtest.ui.home.HomeScreen

@Composable
fun TvApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                onOpenMovie = { row, movie ->
                    navController.navigate(
                        "details/$row/$movie"
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = "details/{row}/{movie}",
            arguments = listOf(
                navArgument("row") {
                    type = NavType.IntType
                },
                navArgument("movie") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val args = requireNotNull(entry.arguments)

            MovieDetails(
                row = args.getInt("row"),
                movie = args.getInt("movie"),
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}