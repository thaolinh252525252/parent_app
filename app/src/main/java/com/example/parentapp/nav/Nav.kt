package com.example.parentapp.nav

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.parentapp.ui.HomeScreen
import com.example.parentapp.ui.PlayerScreen

object Routes {
    const val HOME = "home"
    const val PLAYER = "player"
}

// app/src/main/java/com/example/parentapp/nav/Nav.kt
@Composable
fun AppNav() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(onOpen = { name ->
                nav.navigate("${Routes.PLAYER}/$name")
            })
        }
        composable(
            route = "${Routes.PLAYER}/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: return@composable
            PlayerScreen(name = name, onBack = { nav.popBackStack() })
        }
    }
}

