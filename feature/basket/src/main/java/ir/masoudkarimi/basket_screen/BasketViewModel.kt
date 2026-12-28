package ir.masoudkarimi.basket_screen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.masoudkarimi.basket.ObserveBasketContentUseCase
import ir.masoudkarimi.basket.RemoveFromBasketUseCase
import ir.masoudkarimi.model.Movie
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BasketViewModel @Inject constructor(
    observeBasketContent: ObserveBasketContentUseCase,
    private val removeFromBasket: RemoveFromBasketUseCase
) : ViewModel() {

    val uiState: StateFlow<BasketUiState> = observeBasketContent()
        .map { products ->
            BasketUiState(isLoading = false, movies = products.filterIsInstance<Movie>())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = BasketUiState()
        )

    fun removeMovieFromBasket(movie: Movie) {
        viewModelScope.launch {
            removeFromBasket(movie)
                .onLeft {
                    Log.e("BasketViewModel", "Failed to remove movie from basket: $it")
                }
        }
    }
}
