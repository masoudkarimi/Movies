package ir.masoudkarimi.movies_list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.masoudkarimi.basket.AddItemToBasketUseCase
import ir.masoudkarimi.basket.ObserveBasketContentUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.feature_flag.FeatureFlag
import ir.masoudkarimi.feature_flag.FeatureFlagRepository
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.Product
import ir.masoudkarimi.model.isSameProductAs
import ir.masoudkarimi.movies.GetMoviesListUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoviesListViewModel @Inject constructor(
    private val moviesList: GetMoviesListUseCase,
    private val addToBasket: AddItemToBasketUseCase,
    private val removeFromBasket: RemoveFromBasketUseCase,
    observeBasketContent: ObserveBasketContentUseCase,
    featureFlagRepository: FeatureFlagRepository
) : ViewModel() {

    private var loadJob: Job? = null
    private val _uiState = MutableStateFlow(MoviesListUiState())
    val uiState: StateFlow<MoviesListUiState> = combine(
        _uiState,
        featureFlagRepository.isEnabled(FeatureFlag.ADD_TO_BASKET_IN_LIST_SCREEN.key),
        observeBasketContent()
    ) { state, featureFlagEnabled, basketContent ->
        state.copy(
            isBasketEnabled = featureFlagEnabled,
            basketSize = basketContent.size,
            basketPosterUrls = basketContent.filterIsInstance<Movie>().map { it.posterUrl },
            movies = updateMoviesWithBasketContent(state.movies, basketContent)
        )
    }.onStart {
        // The flow restarts when the screen comes back after a while, the movies are still here then
        if (_uiState.value.movies.isEmpty()) loadMovies()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MoviesListUiState()
    )

    private fun updateMoviesWithBasketContent(
        movies: List<MovieState>,
        basketContent: List<Product>
    ): List<MovieState> {
        return movies.map { movie ->
            movie.copy(isAddedToBasket = basketContent.any(movie.movie::isSameProductAs))
        }
    }

    private fun loadMovies() {
        if (loadJob?.isActive == true) return
        _uiState.update { it.copy(isLoading = true) }
        loadJob = viewModelScope.launch {
            moviesList()
                .onRight { movies -> handleMoviesSuccess(movies) }
                .onLeft { handleMoviesFailure() }
        }
    }

    private fun handleMoviesSuccess(movies: List<Movie>) {
        _uiState.update { state ->
            state.copy(
                isLoading = false,
                error = null,
                movies = movies.map { movie ->
                    MovieState(movie = movie, isAddedToBasket = false)
                }
            )
        }
    }

    private fun handleMoviesFailure() {
        _uiState.update {
            it.copy(isLoading = false, error = "Failed to load movies", movies = emptyList())
        }
    }

    fun addMovieToBasket(movie: Movie) {
        viewModelScope.launch {
            addToBasket(movie)
                .onRight {
                    Log.d("MoviesListViewModel", "Movie added to basket")
                }
                .onLeft {
                    Log.e("MoviesListViewModel", "Failed to add movie to basket: $it")
                }
        }
    }

    fun removeMovieFromBasket(movie: Movie) {
        viewModelScope.launch {
            removeFromBasket(movie)
                .onRight {
                    Log.d("MoviesListViewModel", "Movie removed from basket")
                }
                .onLeft {
                    Log.e("MoviesListViewModel", "Failed to remove movie from basket: $it")
                }
        }
    }

    fun retryClicked() {
        loadMovies()
    }
}