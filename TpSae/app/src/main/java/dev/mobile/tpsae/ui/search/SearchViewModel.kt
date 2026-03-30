package dev.mobile.tpsae.ui.search

import androidx.compose.runtime.collectAsState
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class SearchViewModel(val myRepository: MyRepository) : ViewModel() {

    var title = MutableStateFlow("")
    var studio = MutableStateFlow("")
    var director = MutableStateFlow("")
    var actor = MutableStateFlow("")
    var year = MutableStateFlow(2000)
    var genre = MutableStateFlow("")
    var genreExpanded = MutableStateFlow(false)

    private val _uiState = MutableStateFlow<SearchState>(SearchState.Idle)
    val uiState = _uiState.asStateFlow()

    fun reset() {
        title.value = ""
        studio.value = ""
        director.value = ""
        actor.value = ""
        year.value = 2000
        genre.value = ""
        genreExpanded.value = false
    }

    fun getSearch() {
        _uiState.value = SearchState.Loading

        viewModelScope.launch {
            val response = myRepository.getMovies()

            _uiState.value = when (response) {
                is Resource.Success -> SearchState.SuccessMovies(response.data.results)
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
                SearchViewModel(myRepository = app.repository)
            }
        }
    }
}
