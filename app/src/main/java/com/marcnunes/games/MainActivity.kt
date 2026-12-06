package com.marcnunes.games

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.marcnunes.games.ui.GamesCatalog
import com.marcnunes.games.ui.HomeScreen
import com.marcnunes.games.ui.OnePlayerScreen
import com.marcnunes.games.ui.theme.GamesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GamesTheme {
                val nav = rememberNavController()
                NavHost(navController = nav, startDestination = "home") {
                    composable("home") {
                        HomeScreen(onOpenOnePlayer = { nav.navigate("oneplayer") })
                    }
                    composable("oneplayer") {
                        OnePlayerScreen(
                            onBack = { nav.popBackStack() },
                            onOpen = { id -> nav.navigate("game/$id") }
                        )
                    }
                    composable("game/{id}") { entry ->
                        val id = entry.arguments?.getString("id") ?: ""
                        GamesCatalog.GameRoute(id) { nav.popBackStack() }
                    }
                }
            }
        }
    }
}
