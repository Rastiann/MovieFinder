package dev.mobile.tpsae.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.mobile.tpsae.MyApplication
import dev.mobile.tpsae.data.api.MyRepository
import dev.mobile.tpsae.data.model.Search
import kotlinx.coroutines.flow.MutableStateFlow


class SearchViewModel(val myRepository: MyRepository) : ViewModel() {

    // J'ai fais de la recherche une class comme ça c'est beaucoup plus rapide de récup les données
    var search: MutableStateFlow<Search> = MutableStateFlow(Search())

    var genreExpanded: MutableStateFlow<Boolean> = MutableStateFlow(false)

    fun reset() {
        search.value = Search()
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
