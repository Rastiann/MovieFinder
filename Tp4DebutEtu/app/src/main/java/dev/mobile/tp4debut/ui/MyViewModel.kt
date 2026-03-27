package dev.mobile.tp4debut.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import dev.mobile.tp4debut.data.Todo
import dev.mobile.tp4debut.data.MyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import dev.mobile.tp4debut.MyApplication
import dev.mobile.tp4debut.data.Resource

sealed interface ScreenState {
    object Idle : ScreenState
    object Loading : ScreenState
    data class SuccessTodo(val theTodo: Todo) : ScreenState
    data class SuccessText(val theText: String) : ScreenState
    data class SuccessImage(val theUrl: String) : ScreenState
    data class Error(val message: String) : ScreenState
}

class MyViewModel(private val repository: MyRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ScreenState>(ScreenState.Idle)
    val uiState = _uiState.asStateFlow()


    fun fetchGet() {
        _uiState.value = ScreenState.Loading
        viewModelScope.launch {
            val result = repository.get()


            _uiState.value = when (result) {
                is Resource.Success -> ScreenState.SuccessText(result.data)
                is Resource.Error   -> ScreenState.Error(result.exception.message ?: "Erreur")
            }
        }
    }

    fun fetchPost() {
        _uiState.value = ScreenState.Loading
        viewModelScope.launch {
            val result = repository.post()


            _uiState.value = when (result) {
                is Resource.Success -> ScreenState.SuccessText(result.data)
                is Resource.Error   -> ScreenState.Error(result.exception.message ?: "Erreur")
            }
        }
    }



    fun fetchImage() {
        _uiState.value = ScreenState.Loading
        viewModelScope.launch {
            val result = repository.getImage()


            _uiState.value = when (result) {
                is Resource.Success -> ScreenState.SuccessImage(result.data)
                is Resource.Error   -> ScreenState.Error(result.exception.message ?: "Erreur")
            }
        }
    }



    fun fetchJson(id: Int) {
        _uiState.value = ScreenState.Loading
        viewModelScope.launch {
            val result = repository.getJson(id)


            _uiState.value = when (result) {
                is Resource.Success -> ScreenState.SuccessTodo(result.data)
                is Resource.Error   -> ScreenState.Error(result.exception.message ?: "Erreur")
            }
        }


        _uiState.value = ScreenState.SuccessText("fetchJson")
    }



    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[APPLICATION_KEY] as MyApplication)
                MyViewModel(repository = app.repository)
            }
        }
    }
}