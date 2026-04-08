package dev.mobile.tpsae.ui.listMovies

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.ceil


class ListMoviesViewModel(val myRepository: MyRepository) : ViewModel() {


    var sortExpanded = MutableStateFlow(false)
    var sortLabel = MutableStateFlow(MovieSort.POPULARITY)

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage

    private val _maxPages = MutableStateFlow(1)
    val maxPages: StateFlow<Int> = _maxPages

    private var currentSearch: Search? = null

    private val _uiState = MutableStateFlow<SearchState<List<MovieItem>>>(SearchState.Idle)
    val uiState: StateFlow<SearchState<List<MovieItem>>> = combine(_uiState, sortLabel) { state, sort ->
        if (state is SearchState.Success) {
            val sortedList = when (sort) {
                MovieSort.RATING -> state.data.sortedByDescending { it.voteAverage }
                MovieSort.DATE -> state.data.sortedByDescending { it.releaseDate ?: "" }
                MovieSort.TITLE -> state.data.sortedBy { it.title }
                else -> state.data.sortedByDescending { it.popularity }
            }
            SearchState.Success(sortedList)
        } else {
            state
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchState.Idle)

    fun loadSearch(search: Search) {
        currentSearch = search
        _currentPage.value = 1
        _maxPages.value = ceil(search.maxResults.toDouble() / 20.0).toInt().coerceAtLeast(1) //on divise maxResults par 20 et on arrondit au supérieur
        fetchMovies()
    }

    fun nextPage() {
        if (_currentPage.value < _maxPages.value) {
            _currentPage.value += 1
            fetchMovies()
        }
    }

    fun previousPage() {
        if (_currentPage.value > 1) {
            _currentPage.value -= 1
            fetchMovies()
        }
    }

    private fun fetchMovies() {
        val search = currentSearch ?: return
        viewModelScope.launch {
            _uiState.value = SearchState.Loading

            val response = myRepository.getMovies(search, page = _currentPage.value)

            _uiState.value = when (response) {
                is Resource.Success -> {
                    // Si on est sur la dernière page, on coupe la liste pour respecter le maxResults exact
                    val results = if (_currentPage.value == _maxPages.value) {
                        val remainingInTotal = search.maxResults - ((_currentPage.value - 1) * 20)
                        if (remainingInTotal in 1..19) {
                            response.data.results.take(remainingInTotal)
                        } else {
                            response.data.results
                        }
                    } else {
                        response.data.results
                    }
                    SearchState.Success(results)
                }

                is Resource.Error -> SearchState.Error(
                    response.exception.message ?: "Erreur Inattendue"
                )
            }
        }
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
