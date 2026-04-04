package dev.mobile.tpsae.ui

import dev.mobile.tpsae.data.model.MovieItem

sealed interface SearchState<out T> {

    object Idle : SearchState<Nothing>
    object Loading : SearchState<Nothing>
    data class Success<T>(val data: T) : SearchState<T>
    data class Error(val message: String) : SearchState<Nothing>

}