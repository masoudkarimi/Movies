package ir.masoudkarimi.movie_detail

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.masoudkarimi.basket.AddItemToBasketUseCase
import ir.masoudkarimi.basket.ObserveItemInBasketUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.model.Movie
import ir.masoudkarimi.model.MovieDetail
import ir.masoudkarimi.movies.GetAdjacentMoviesUseCase
import ir.masoudkarimi.movies.GetMovieDetailUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetail: GetMovieDetailUseCase,
    private val getAdjacentMovies: GetAdjacentMoviesUseCase,
    private val addToBasket: AddItemToBasketUseCase,
    private val removeFromBasket: RemoveFromBasketUseCase,
    private val observeItemInBasket: ObserveItemInBasketUseCase
) : ViewModel() {

    private val movieId = savedStateHandle.get<String>("movieId")?.toIntOrNull()
    private var detailJob: Job? = null
    private var adjacentMoviesJob: Job? = null
    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState
        .onStart {
            // The flow restarts when the screen comes back after a while, the movie is still here then
            if (_uiState.value.detail == null) loadMovie()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MovieDetailUiState()
        )

    private fun loadMovie() {
        if (movieId != null) {
            fetchMovieDetails(movieId)
            fetchAdjacentMovies(movieId)
        } else {
            setErrorState(ERROR_MISSING_MOVIE_ID)
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        _uiState.update { it.copy(isLoading = isLoading) }
    }

    private fun setErrorState(message: String) {
        _uiState.update { it.copy(isLoading = false, error = message) }
    }

    private fun setMovieDetails(detail: MovieDetail) {
        _uiState.update { it.copy(isLoading = false, detail = detail, error = null) }
    }

    private fun fetchMovieDetails(movieId: Int) {
        if (detailJob?.isActive == true) return
        setLoadingState(true)
        detailJob = viewModelScope.launch {
            getMovieDetail(movieId)
                .onRight { detail ->
                    setMovieDetails(detail)
                    checkItemInBasket(detail.movie)
                }
                .onLeft {
                    setErrorState(ERROR_LOADING_DETAILS)
                }
        }
    }

    /** The neighbours are an extra, so the screen works without them when they can't be loaded. */
    private fun fetchAdjacentMovies(movieId: Int) {
        if (adjacentMoviesJob?.isActive == true) return
        adjacentMoviesJob = viewModelScope.launch {
            getAdjacentMovies(movieId)
                .onRight { adjacentMovies ->
                    _uiState.update { it.copy(adjacentMovies = adjacentMovies) }
                }
        }
    }

    fun addMovieToBasket(movie: Movie) {
        viewModelScope.launch {
            addToBasket(movie)
                .onRight {
                    Log.d("MovieDetailViewModel", "Movie added to basket")
                }
                .onLeft {
                    Log.e("MovieDetailViewModel", "Failed to add movie to basket: $it")
                }
        }
    }

    fun removeMovieFromBasket(movie: Movie) {
        viewModelScope.launch {
            removeFromBasket(movie)
                .onRight {
                    Log.d("MovieDetailViewModel", "Movie removed from basket")
                }
                .onLeft {
                    Log.e("MovieDetailViewModel", "Failed to remove movie from basket: $it")
                }
        }
    }

    private fun checkItemInBasket(movie: Movie) {
        viewModelScope.launch {
            observeItemInBasket(movie)
                .collect { isAddedToBasket ->
                    _uiState.update {
                        it.copy(
                            isAddedToBasket = isAddedToBasket
                        )
                    }
                }
        }
    }

    fun retryClicked() {
        loadMovie()
    }

    companion object {
        private const val ERROR_LOADING_DETAILS = "Failed to load movie details"
        private const val ERROR_MISSING_MOVIE_ID = "Missing movie ID"
    }
}