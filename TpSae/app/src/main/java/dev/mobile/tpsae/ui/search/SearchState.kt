package dev.mobile.tpsae.ui.search

import dev.mobile.tpsae.data.model.MovieItem

sealed interface SearchState {
    object Idle : SearchState
    object Loading : SearchState
    data class SuccessMovies(val movies: List<MovieItem>) : SearchState
    data class Error(val message: String) : SearchState

}