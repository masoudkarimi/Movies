package ir.masoudkarimi.movies

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import ir.masoudkarimi.basket_screen.BasketScreen
import ir.masoudkarimi.movie_detail.MovieDetailScreen
import ir.masoudkarimi.movies_list.MoviesListScreen

private const val MOVIES_ROUTE = "movies"
private const val BASKET_ROUTE = "basket"
private const val MOVIE_DETAIL_ROUTE = "movie/detail/{movieId}"

private fun movieDetailRoute(movieId: Int) = "movie/detail/$movieId"

@Composable
fun MoviesApp(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = MOVIES_ROUTE,
    ) {
        composable(route = MOVIES_ROUTE) {
            MoviesListScreen(
                onMovieClick = { movie ->
                    navController.navigate(movieDetailRoute(movie.id)) { launchSingleTop = true }
                },
                onBasketClick = {
                    navController.navigate(BASKET_ROUTE) { launchSingleTop = true }
                }
            )
        }
        composable(route = BASKET_ROUTE) {
            BasketScreen(
                // Popping to the start instead of navigating up makes a double tap harmless
                onBackClick = { navController.popBackStack(MOVIES_ROUTE, inclusive = false) },
                onMovieClick = { movie ->
                    navController.navigate(movieDetailRoute(movie.id)) { launchSingleTop = true }
                }
            )
        }
        composable(
            route = MOVIE_DETAIL_ROUTE,
            arguments = listOf(
                navArgument("movieId") {
                    type = NavType.StringType
                }
            )
        ) {
            MovieDetailScreen(
                onBackClick = { navController.popBackStack(MOVIE_DETAIL_ROUTE, inclusive = true) },
                onAdjacentMovieClick = { movie ->
                    // Going along the strip replaces the movie, so back always leaves the detail
                    navController.navigate(movieDetailRoute(movie.id)) {
                        popUpTo(MOVIE_DETAIL_ROUTE) { inclusive = true }
                    }
                }
            )
        }
    }
}
