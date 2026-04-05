package dev.mobile.tpsae.ui.listMovies

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.mobile.tpsae.MyApplication
import dev.mobile.tpsae.data.api.MyRepository
import dev.mobile.tpsae.data.api.Resource
import dev.mobile.tpsae.data.model.MovieItem
import dev.mobile.tpsae.data.model.Search
import dev.mobile.tpsae.ui.SearchState
import io.ktor.util.Hash.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


class ListMoviesViewModel(val myRepository: MyRepository) : ViewModel() {

    var sortExpanded = MutableStateFlow(false)
    var sortLabel = MutableStateFlow("Popularité")


    private val _uiState = MutableStateFlow<SearchState<List<MovieItem>>>(SearchState.Idle)
    val uiState: StateFlow<SearchState<List<MovieItem>>> = combine(_uiState,sortLabel) {
        state, sort ->
        if (state is SearchState.Success) {
            val sortedList = when (sort) {
                "Note" -> state.data.sortedByDescending { it.voteAverage }
                "Date" -> state.data.sortedByDescending { it.releaseDate ?: "" }
                "Titre" -> state.data.sortedBy { it.title }
                else -> state.data.sortedByDescending { it.popularity }
            }
            SearchState.Success(sortedList)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchState.Idle)

    fun getSearch(search: Search) {

        viewModelScope.launch {
            _uiState.value = SearchState.Loading

            val response = myRepository.getMovies(search)

            _uiState.value = when (response) {
                is Resource.Success -> {
                    SearchState.Success(response.data.results)
                }

                is Resource.Error -> SearchState.Error(
                    response.exception.message ?: "Erreur Inattendue"
                )
            }

        }

    }

    fun clearError() {
        _uiState.value = SearchState.Success(emptyList())
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[APPLICATION_KEY] as MyApplication)
                ListMoviesViewModel(myRepository = app.repository)
            }
        }
    }
}
