package com.example.mithaimahima.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mithaimahima.data.local.GameDatabase
import com.example.mithaimahima.ui.game.GameIntent
import com.example.mithaimahima.ui.game.GameScreen
import com.example.mithaimahima.ui.game.GameViewModel
import com.example.mithaimahima.ui.intro.CharacterIntroScreen
import com.example.mithaimahima.ui.level.LevelSelectionScreen

sealed class Screen(val route: String) {
    object LevelSelection : Screen("level_selection")
    object CharacterIntro : Screen("character_intro/{levelId}") {
        fun createRoute(levelId: Int) = "character_intro/$levelId"
    }
    object Game : Screen("game/{levelId}") {
        fun createRoute(levelId: Int) = "game/$levelId"
    }
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val database = GameDatabase.getDatabase(context)

    NavHost(navController = navController, startDestination = Screen.LevelSelection.route) {
        composable(Screen.LevelSelection.route) {
            LevelSelectionScreen(
                onLevelSelected = { levelId ->
                    navController.navigate(Screen.CharacterIntro.createRoute(levelId))
                },
                database = database
            )
        }
        composable(
            route = Screen.CharacterIntro.route,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            CharacterIntroScreen(
                levelId = levelId,
                onStartLevel = {
                    navController.navigate(Screen.Game.createRoute(levelId))
                }
            )
        }
        composable(
            route = Screen.Game.route,
            arguments = listOf(navArgument("levelId") { type = NavType.IntType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getInt("levelId") ?: 1
            val viewModel: GameViewModel = viewModel()
            
            // Initialize the level in ViewModel
            viewModel.handleIntent(GameIntent.SelectLevel(levelId))
            
            GameScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack(Screen.LevelSelection.route, false) }
            )
        }
    }
}
