package dev.mobile.tpsae.ui.movie

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mobile.tpsae.data.api.MyRepository
import dev.mobile.tpsae.data.api.Resource
import dev.mobile.tpsae.data.model.MovieFullDetails
import dev.mobile.tpsae.ui.SearchState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import dev.mobile.tpsae.MyApplication


class MovieViewModel(val myRepository: MyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchState<MovieFullDetails>>(SearchState.Idle)
    val uiState = _uiState.asStateFlow()

    fun get(movieId: Int) {

        viewModelScope.launch {
            _uiState.value = SearchState.Loading

            val response = myRepository.getMovieDetails(movieId)

            _uiState.value = when (response) {
                is Resource.Success -> {
                    SearchState.Success(response.data)
                }

                is Resource.Error -> SearchState.Error(
                    response.exception.message ?: "Erreur Inattendue"
                )
            }

        }

    }

    fun clearError() {
        _uiState.value = SearchState.Idle
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[APPLICATION_KEY] as MyApplication)
                MovieViewModel(myRepository = app.repository)
            }
        }
    }
}
