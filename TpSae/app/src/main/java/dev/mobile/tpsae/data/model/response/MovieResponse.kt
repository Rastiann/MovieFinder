package dev.mobile.tpsae.data.model.response

import dev.mobile.tpsae.data.model.MovieItem
import kotlinx.serialization.Serializable

@Serializable
data class MovieResponse(
    val results: List<MovieItem>,
)