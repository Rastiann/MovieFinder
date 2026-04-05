package dev.mobile.tpsae.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.mobile.tpsae.MyApplication
import dev.mobile.tpsae.data.api.GenreResponse
import dev.mobile.tpsae.data.api.MyRepository
import dev.mobile.tpsae.data.api.Resource
import dev.mobile.tpsae.data.model.Genre
import dev.mobile.tpsae.data.model.Search
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch


class SearchViewModel(val myRepository: MyRepository) : ViewModel() {

    // J'ai fais de la recherche une class comme ça c'est beaucoup plus rapide de récup les données
    var search: MutableStateFlow<Search> = MutableStateFlow(Search())
    var genres : MutableStateFlow<List<Genre>> = MutableStateFlow(emptyList())
    var genreExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)

    fun reset() {
        search.value = Search()
    }

    fun getGenres() {
        viewModelScope.launch {
            val response = myRepository.getGenres()

            if (response is Resource.Success) {
                genres.value = response.data.genres
            }

        }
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
