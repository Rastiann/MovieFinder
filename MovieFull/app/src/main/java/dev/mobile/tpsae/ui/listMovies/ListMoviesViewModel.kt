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

    private val _allMovies = MutableStateFlow<List<MovieItem>>(emptyList())

    //permet de savoir si on est en train de charger des données
    private val _loadState = MutableStateFlow<SearchState<Unit>>(SearchState.Idle)

    private var currentSearch: Search? = null

    //le combine permet à l'uistate de ré-exécuté le dès que l'un des 4 flows change
    val uiState: StateFlow<SearchState<List<MovieItem>>> = combine(
        _allMovies,
        sortLabel,
        _currentPage,
        _loadState
    ) { allMovies, sort, page, loadState ->
        when (loadState) {
            is SearchState.Loading -> SearchState.Loading
            is SearchState.Error -> SearchState.Error(loadState.message)
            else -> {
                if (allMovies.isEmpty()) {
                    SearchState.Success(emptyList())
                } else {

                    //trie des films selon le filtre choisi
                    val sortedFullList = when (sort) {
                        MovieSort.RATING -> allMovies.sortedByDescending { it.voteAverage }
                        MovieSort.DATE -> allMovies.sortedByDescending { it.releaseDate ?: "" }
                        MovieSort.TITLE -> allMovies.sortedBy { it.title }
                        else -> allMovies.sortedByDescending { it.popularity }
                    }

                    //calcul pour le ré-affichage suite au trie
                    val startIndex = (page - 1) * 20
                    val pageResults = sortedFullList.drop(startIndex).take(20)

                    SearchState.Success(pageResults)
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SearchState.Idle)

    fun loadSearch(search: Search) {
        currentSearch = search
        _currentPage.value = 1
        _maxPages.value = ceil(search.maxResults.toDouble() / 20.0).toInt().coerceAtLeast(1) //on divise maxResults par 20 et on arrondit au supérieur
        get()
    }

    fun nextPage() {
        if (_currentPage.value < _maxPages.value) {
            _currentPage.value += 1
        }
    }

    fun previousPage() {
        if (_currentPage.value > 1) {
            _currentPage.value -= 1
        }
    }

    private fun get() {
        val search = currentSearch ?: return //par mesure de sécurité on vérifie que currentSearch n'est pas null
        viewModelScope.launch {
            _loadState.value = SearchState.Loading
            val accumulatedMovies = mutableListOf<MovieItem>()
            var hasError = false
            var errorMsg = ""

            val targetPages = _maxPages.value

            //chargement de toutes les pages nécessaires
            for (p in 1..targetPages) {
                val response = myRepository.getMovies(search, page = p)
                if (response is Resource.Success) {
                    accumulatedMovies.addAll(response.data.results)
                    //si l'API renvoie moins de 20 résultats, c'est qu'il n'y a plus rien après
                    if (response.data.results.size < 20) break
                } else if (response is Resource.Error) {
                    hasError = true
                    errorMsg = response.exception.message ?: "Erreur de connexion"
                    break
                }
            }

            if (hasError) {
                _loadState.value = SearchState.Error(errorMsg)
            } else {
                //on garde exactement ce qu'on a trouvé (bridé par maxResults)
                val finalMovies = accumulatedMovies.take(search.maxResults)
                _allMovies.value = finalMovies

                //recalcul du nombre de page après la réception des films
                _maxPages.value = ceil(finalMovies.size.toDouble() / 20.0).toInt().coerceAtLeast(1)

                _loadState.value = SearchState.Success(Unit)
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
