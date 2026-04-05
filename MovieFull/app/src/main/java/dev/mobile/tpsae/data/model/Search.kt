package dev.mobile.tpsae.data.model

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.serialization.Serializable

@Serializable
data class Search(
    var title: String = "",
    var studio: String = "",
    var director: String = "",
    var actor: String = "",
    var year: Int = 0,
    var genre: String = "",
    var genreId: Int? = null,
)
