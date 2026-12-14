package hr.preschool.game.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hr.preschool.game.PreschoolApp
import hr.preschool.game.games.Game
import hr.preschool.game.games.GameHost
import hr.preschool.game.ui.home.HomeScreen
import hr.preschool.game.ui.levels.LevelSelectScreen
import hr.preschool.game.ui.settings.SettingsScreen
import hr.preschool.game.ui.settings.SettingsViewModel

private object Routes {
    const val ARG_GAME = "game"
    const val ARG_LEVEL = "level"

    const val HOME = "home"
    const val SETTINGS = "settings"
    const val LEVELS = "levels/{$ARG_GAME}"
    const val PLAY = "play/{$ARG_GAME}/{$ARG_LEVEL}"

    fun levels(game: Game) = "levels/${game.name}"

    fun play(game: Game, level: Int) = "play/${game.name}/$level"
}

private fun NavBackStackEntry.game(): Game = Game.valueOf(requireNotNull(arguments?.getString(Routes.ARG_GAME)))

private fun NavBackStackEntry.level(): Int = arguments?.getInt(Routes.ARG_LEVEL) ?: 0

/** Screen flow: home → level list of a game → one level. */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as PreschoolApp
    val settingsViewModel: SettingsViewModel = viewModel { SettingsViewModel(app.settingsRepository) }
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                settingsViewModel = settingsViewModel,
                onGameSelected = { navController.navigate(Routes.levels(it)) { launchSingleTop = true } },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) { launchSingleTop = true } },
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(settingsViewModel, onBack = goBack)
        }
        composable(
            route = Routes.LEVELS,
            arguments = listOf(navArgument(Routes.ARG_GAME) { type = NavType.StringType }),
        ) { entry ->
            val game = entry.game()
            LevelSelectScreen(
                game = game,
                settingsViewModel = settingsViewModel,
                onLevelSelected = { navController.navigate(Routes.play(game, it)) { launchSingleTop = true } },
                onBack = goBack,
            )
        }
        composable(
            route = Routes.PLAY,
            arguments = listOf(
                navArgument(Routes.ARG_GAME) { type = NavType.StringType },
                navArgument(Routes.ARG_LEVEL) { type = NavType.IntType },
            ),
        ) { entry ->
            val game = entry.game()
            val level = entry.level()
            GameHost(
                game = game,
                level = level,
                onNextLevel = {
                    navController.navigate(Routes.play(game, level + 1)) { popUpTo(Routes.LEVELS) }
                },
                onExit = goBack,
            )
        }
    }
}
